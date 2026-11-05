package com.projects.AirbnbApp.service;

import com.projects.AirbnbApp.dto.*;
import com.projects.AirbnbApp.entity.*;
import com.projects.AirbnbApp.entity.enums.BookingStatus;
import com.projects.AirbnbApp.exception.ResourceNotFoundException;
import com.projects.AirbnbApp.exception.UnauthorizedException;
import com.projects.AirbnbApp.repository.*;
import com.projects.AirbnbApp.service.BookingService;
import com.projects.AirbnbApp.service.PricingUpdateService;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
//import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final InventoryRepository inventoryRepository;

    private final PricingUpdateService pricingUpdateService;

    private final ModelMapper modelMapper;
    private final EntityManager entityManager;
    private final CheckoutService checkoutService;

    @Value("${frontend.url}")
    private String frontEndUrl;

    @Override
    @Transactional
    public BookingDTO initialiseBooking(BookingRequestDTO bookingRequestDTO) {
        log.info("Initialising booking for room {} in hotel {} between {} and {}",
                bookingRequestDTO.getRoomId(), bookingRequestDTO.getHotelId(),
                bookingRequestDTO.getCheckInDate(), bookingRequestDTO.getCheckOutDate());

        Hotel hotel = hotelRepository.findById(bookingRequestDTO.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID:" + bookingRequestDTO.getHotelId()));

        Room room = roomRepository.findById(bookingRequestDTO.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID:" + bookingRequestDTO.getRoomId()));

        // Initialise provisional booking record only (No inventory lock here)
        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .checkInDate(bookingRequestDTO.getCheckInDate())
                .checkOutDate(bookingRequestDTO.getCheckOutDate())
                .roomsCount(bookingRequestDTO.getRoomsCount())
                .amount(BigDecimal.TEN) // Or calculated base amount
                .user(getCurrentUser())
                .build();

        booking = bookingRepository.save(booking);


        return modelMapper.map(booking, BookingDTO.class);
    }

    @Override
    @Transactional
    public BookingDTO addGuests(Long bookingId, List<GuestDTO> guestDTOList) {
        log.info("Adding guests and locking inventory for booking ID: {}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID:" + bookingId));

        User user= getCurrentUser();
        if(!user.getId().equals(booking.getUser().getId())){ throw new UnauthorizedException("Booking and user mismatch for ID:"+user.getId());}
        if (hasBookingExpired(booking)) {
            throw new IllegalStateException("Booking has expired with ID:" + bookingId);
        }

        if (booking.getBookingStatus() != BookingStatus.RESERVED) {
            throw new IllegalStateException("Booking is not in a reservable state with ID:" + bookingId);
        }

        // 1. Lock inventory and update reservedCount using the reusable helper
        if (booking.getBookingStatus() == BookingStatus.RESERVED) {
            lockAndReserveInventory(booking);
        }



        entityManager.flush();

        // 2. Persist guests and attach to booking
        for (GuestDTO guestDTO : guestDTOList) {
            Guest guest = modelMapper.map(guestDTO, Guest.class);
            guest.setUser(user);
            guest = guestRepository.save(guest);
            booking.getGuests().add(guest);
        }


        //booking.setBookingStatus(BookingStatus.CONFIRMED);
        booking.setBookingStatus(BookingStatus.GUEST_ADDED);

        booking = bookingRepository.save(booking);

        // 3. Trigger pricing recalculation once confirmed
        pricingUpdateService.updateHotelPrices(booking.getHotel());




        return modelMapper.map(booking, BookingDTO.class);
    }

    @Override
    @Transactional
    public String initiatePayments(Long bookingId) {

        Booking booking= bookingRepository.findById(bookingId).orElseThrow(()->new ResourceNotFoundException("Booking not found with id:"+ bookingId));

        User user=getCurrentUser();

        if(!user.getId().equals(booking.getUser().getId())){ throw new UnauthorizedException("Booking and user mismatch for ID:"+user.getId());}

        if (hasBookingExpired(booking)) { throw new IllegalStateException("Booking has expired with ID:" + bookingId); }


         String sessionUrl= checkoutService.getCheckoutSession(booking, frontEndUrl+"/payments/success", frontEndUrl+"/payments/failure");


        booking.setBookingStatus(BookingStatus.PAYMENT_PENDING);
        bookingRepository.save(booking);

        return sessionUrl;
    }

    @Override
    @Transactional
    public void capturePayment(Event event) {

        log.info("WEBHOOK RECEIVED - Event type: {}", event.getType());

        if ("checkout.session.completed".equals(event.getType())) {
            log.info("Processing checkout.session.completed...");

            String sessionId=null;

//            try{
                // session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);

            try {
                // Method 1: Try standard Stripe deserializer first
                if (event.getDataObjectDeserializer().getObject().isPresent()) {
                    Session session = (Session) event.getDataObjectDeserializer().getObject().get();
                    sessionId = session.getId();
                } else {
                    // Method 2: Fallback to parsing raw JSON string if deserialization fails
                    log.warn("Standard deserialization failed. Falling back to raw JSON extraction for event: {}", event.getId());
                    String rawJson = event.getDataObjectDeserializer().getRawJson();

                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(rawJson);

                    if (jsonNode.has("id")) {
                        sessionId = jsonNode.get("id").asText();
                    }
                }
            }
            catch(Exception e){
                log.error("Failed to deserialize stripe envent object: "+ e.getMessage());
            }


            //if (session == null || session.getId() == null) {
            if(sessionId==null){
                log.error("Failed to extract session from event ID: {}", event.getId());
                return;
            }

            //String sessionId = session.getId();
            String finalSessionId = sessionId;
            Booking booking =
                    bookingRepository.findByPaymentSessionId(sessionId).orElseThrow(() ->
                            new ResourceNotFoundException("Booking not found for session ID: "+ finalSessionId));

            log.info("Found booking ID: {}, current status: {}", booking.getId(), booking.getBookingStatus());


            booking.setBookingStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            log.info("Booking status updated to CONFIRMED and saved!");

            inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(), booking.getCheckInDate(),
                    booking.getCheckOutDate(), booking.getRoomsCount());

            inventoryRepository.confirmBooking(booking.getRoom().getId(), booking.getCheckInDate(),
                    booking.getCheckOutDate(), booking.getRoomsCount());


            log.info("Successfully confirmed the booking for Booking ID: {}", booking.getId());
        }
            else {
            log.warn("Unhandled event type: {}", event.getType());
        }
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(
                () -> new ResourceNotFoundException("Booking not found with id: "+bookingId)
        );
        User user = getCurrentUser();
        if (!user.getId().equals(booking.getUser().getId())) {
            throw new UnauthorizedException("Booking does not belong to this user with id: "+user.getId());
        }

        if(booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed bookings can be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(), booking.getCheckInDate(),
                booking.getCheckOutDate(), booking.getRoomsCount());

        inventoryRepository.cancelBooking(booking.getRoom().getId(), booking.getCheckInDate(),
                booking.getCheckOutDate(), booking.getRoomsCount());

        // handle the refund

        try {
            Session session = Session.retrieve(booking.getPaymentSessionId());
            RefundCreateParams refundParams = RefundCreateParams.builder()
                    .setPaymentIntent(session.getPaymentIntent())
                    .build();

            Refund.create(refundParams);
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getBookingStatus(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(
                () -> new ResourceNotFoundException("Booking not found with id: "+bookingId)
        );
        User user = getCurrentUser();
        if (!user.equals(booking.getUser())) {
            throw new UnauthorizedException("Booking does not belong to this user with id: "+user.getId());
        }

        return booking.getBookingStatus().name();
    }

    @Override
    public List<BookingDTO> getUserBookings() {
        User user=getCurrentUser();
        return bookingRepository.findByUser(user).stream()
                .map(booking->modelMapper.map(booking, BookingDTO.class))
                .collect(Collectors.toList());
    }

    //extra methods
    @Override
    public List<BookingDTO> getAllBookingsByHotelId(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel not " +
                "found with ID: "+hotelId));
        User user = getCurrentUser();

        log.info("Getting all booking for the hotel with ID: {}", hotelId);

        if(!user.getId().equals(hotel.getOwner().getId())) throw new AccessDeniedException("You are not the owner of hotel with id: "+hotelId);

        List<Booking> bookings = bookingRepository.findByHotel(hotel);

        return bookings.stream()
                .map((element) -> modelMapper.map(element, BookingDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public HotelReportDTO getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate) {
        Hotel hotel = hotelRepository.findById(hotelId)
                                     .orElseThrow(() -> new ResourceNotFoundException("Hotel not " +"found with ID: "+hotelId));
        User user = getCurrentUser();

        log.info("Generating report for hotel with ID: {}", hotelId);

        if(!user.getId().equals(hotel.getOwner().getId())) throw new AccessDeniedException("You are not the owner of hotel with id: "+hotelId);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Booking> bookings = bookingRepository.findByHotelAndCreatedAtBetween(hotel, startDateTime, endDateTime);

        Long confirmedBookings=bookings.stream()
                .filter(booking -> booking.getBookingStatus()==BookingStatus.CONFIRMED)
                .count();

        BigDecimal totalRevenue=bookings.stream()
                .filter(booking -> booking.getBookingStatus()==BookingStatus.CONFIRMED)
                .map(booking -> booking.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgRevenue=confirmedBookings==0 ? BigDecimal.ZERO : totalRevenue.divide(BigDecimal.valueOf(confirmedBookings), RoundingMode.DOWN);


        return new HotelReportDTO(confirmedBookings, totalRevenue, avgRevenue);
    }


    /**
     * Reusable helper to lock inventory and increment reservedCount atomically.
     */
    private void lockAndReserveInventory(Booking booking) {

        log.info("FINAL QUERY PARAMS -> RoomId: {}, StartDate: {}, EndDate: {}, RoomsCount: {}",
                booking.getRoom().getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getRoomsCount());

        Long roomId = booking.getRoom() != null ? booking.getRoom().getId() : null;
        LocalDate startDate = booking.getCheckInDate();
        LocalDate endDate = booking.getCheckOutDate();
        Integer roomsCount = booking.getRoomsCount() != null ? booking.getRoomsCount() : 1;

        if (roomId == null || startDate == null || endDate == null) {
            throw new IllegalArgumentException("Booking is missing required room or date information.");
        }

        log.info("Executing findAndLockAvailableInventory with roomId={}, startDate={}, endDate={}, roomsCount={}",
                roomId, startDate, endDate, roomsCount);


        List<Inventory> inventoryList = inventoryRepository.findAndLockAvailableInventory(roomId, startDate, endDate, roomsCount);
//                booking.getRoom().getId(),
//                booking.getCheckInDate(),
//                booking.getCheckOutDate(),
//                booking.getRoomsCount()
//        );

        long dateCount = ChronoUnit.DAYS.between(startDate, endDate); //(booking.getCheckInDate(), booking.getCheckOutDate()) ; //+ 1;

        if (inventoryList.size() != dateCount) {
            throw new IllegalStateException("Rooms no longer available for the requested duration.");
        }

        for (Inventory inventory : inventoryList) {
            inventory.setReservedCount(inventory.getReservedCount() + roomsCount); // booking.getRoomsCount());
            inventoryRepository.save(inventory);
        }
    }

    public boolean hasBookingExpired(Booking booking) {
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }

    public User getCurrentUser() {

        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}