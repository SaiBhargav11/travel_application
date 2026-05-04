package com.devcula.dao;
import com.devcula.bean.Booking;
import com.devcula.bean.Hotel;
import com.devcula.bean.Passenger;
import com.devcula.bean.User;
import com.devcula.entity.BookingEntity;
import com.devcula.entity.HotelEntity;
import com.devcula.entity.PassengerEntity;
import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
public class BookDAO {
    private List<BookingEntity> loadBookings() {
        return JsonStore.readAll(JsonStore.BOOKINGS, new TypeToken<List<BookingEntity>>(){}.getType());
    }
    private List<PassengerEntity> loadPassengers() {
        return JsonStore.readAll(JsonStore.PASSENGERS, new TypeToken<List<PassengerEntity>>(){}.getType());
    }
    private int nextBookingId(List<BookingEntity> list) {
        int max = 0;
        for (BookingEntity b : list) { if (b.getBookingId() != null && b.getBookingId() > max) max = b.getBookingId(); }
        return max + 1;
    }
    private int nextPassengerId(List<PassengerEntity> list) {
        int max = 0;
        for (PassengerEntity p : list) { if (p.getPassengerId() != null && p.getPassengerId() > max) max = p.getPassengerId(); }
        return max + 1;
    }
    public Booking saveBooking(Booking booking, List<Passenger> passengers) throws Exception {
        List<BookingEntity> bookings = loadBookings();
        List<PassengerEntity> passengerEntities = loadPassengers();
        BookingEntity be = new BookingEntity();
        be.setBookingId(nextBookingId(bookings));
        be.setBookingDate(booking.getBookingDate()); be.setBookingType(booking.getBookingType());
        be.setDestination(booking.getDestination()); be.setFare(booking.getFare());
        be.setTravelClass(booking.getTravelClass()); be.setJourneyDate(booking.getJourneyDate());
        be.setNoOfPassengers(booking.getNoOfPassengers()); be.setSource(booking.getSource());
        be.setTransactionId(booking.getTransactionId()); be.setUserEmailId(booking.getUserEmailId());
        be.setEntityId(booking.getEntityId()); be.setEntityName(booking.getEntityName());
        be.setArrival(booking.getArrival()); be.setDeparture(booking.getDeparture());
        be.setFeedback("null"); be.setRated('N');
        bookings.add(be);
        JsonStore.writeAll(JsonStore.BOOKINGS, bookings);
        booking.setBookingId(be.getBookingId());
        int nextPid = nextPassengerId(passengerEntities);
        for (Passenger p : passengers) {
            PassengerEntity pe = new PassengerEntity();
            pe.setPassengerId(nextPid++);
            pe.setAge(p.getAge()); pe.setBookingId(booking.getBookingId());
            pe.setGender(p.getGender()); pe.setName(p.getName());
            passengerEntities.add(pe);
        }
        JsonStore.writeAll(JsonStore.PASSENGERS, passengerEntities);
        return booking;
    }
    public List<Booking> fetchUserBookings(String emailId) throws Exception {
        List<BookingEntity> all = loadBookings();
        List<Booking> bookings = new ArrayList<>();
        for (BookingEntity be : all) {
            if (!emailId.equalsIgnoreCase(be.getUserEmailId())) continue;
            Booking b = new Booking();
            b.setBookingDate(be.getBookingDate()); b.setBookingId(be.getBookingId());
            b.setBookingType(be.getBookingType()); b.setTravelClass(be.getTravelClass());
            b.setDestination(be.getDestination()); b.setEntityId(be.getEntityId());
            b.setEntityName(be.getEntityName()); b.setFare(be.getFare());
            b.setJourneyDate(be.getJourneyDate()); b.setNoOfPassengers(be.getNoOfPassengers());
            b.setSource(be.getSource()); b.setTransactionId(be.getTransactionId());
            b.setUserEmailId(be.getUserEmailId()); b.setArrival(be.getArrival());
            b.setDeparture(be.getDeparture()); b.setFeedback(be.getFeedback());
            b.setRated(be.getRated());
            bookings.add(b);
        }
        if (bookings.isEmpty()) throw new Exception("Book.NO_BOOKINGS_FOUND");
        return bookings;
    }
    public void saveFeedback(Booking booking) throws Exception {
        List<BookingEntity> all = loadBookings();
        for (BookingEntity be : all) {
            if (be.getBookingId().equals(booking.getBookingId())) { be.setFeedback(booking.getFeedback()); break; }
        }
        JsonStore.writeAll(JsonStore.BOOKINGS, all);
    }
    public Hotel checkHotelBookings(User user) throws Exception {
        List<BookingEntity> all = loadBookings();
        LocalDate today = LocalDate.now();
        for (BookingEntity be : all) {
            if (!user.getEmailId().equalsIgnoreCase(be.getUserEmailId())) continue;
            if (!"HOTEL".equals(be.getBookingType())) continue;
            if (be.getRated() == null || be.getRated() != 'N') continue;
            String dep = be.getDeparture();
            if (dep == null) continue;
            String[] parts = dep.split("-");
            if (parts.length != 3) continue;
            LocalDate checkOut = LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            if (!checkOut.isAfter(today)) {
                Hotel hotel = new Hotel();
                hotel.setHotelId(Integer.parseInt(be.getEntityId()));
                hotel.setHotelName(be.getEntityName());
                hotel.setCity(be.getSource());
                hotel.setPrice(new Double(be.getBookingId()));
                return hotel;
            }
        }
        throw new Exception("No hotel bookings available to rate.");
    }
    public String submitHotelRating(Hotel hotel) throws Exception {
        List<HotelEntity> hotels = JsonStore.readAll(JsonStore.HOTELS, new TypeToken<List<HotelEntity>>(){}.getType());
        for (HotelEntity he : hotels) {
            if (he.getHotelId().equals(hotel.getHotelId())) {
                double prev = he.getRating() != null ? he.getRating() : 0;
                double times = he.getTimesRated() != null ? he.getTimesRated() : 0;
                he.setRating((prev * times + hotel.getRating()) / (times + 1));
                he.setTimesRated(times + 1);
                break;
            }
        }
        JsonStore.writeAll(JsonStore.HOTELS, hotels);
        List<BookingEntity> bookings = loadBookings();
        for (BookingEntity be : bookings) {
            if (be.getBookingId().equals(hotel.getPrice().intValue())) { be.setRated('Y'); break; }
        }
        JsonStore.writeAll(JsonStore.BOOKINGS, bookings);
        return "Rating saved successfully";
    }
    public void cancelBooking(Booking booking) throws Exception {
        List<BookingEntity> all = loadBookings();
        all.removeIf(be -> be.getBookingId().equals(booking.getBookingId()));
        JsonStore.writeAll(JsonStore.BOOKINGS, all);
    }
}
