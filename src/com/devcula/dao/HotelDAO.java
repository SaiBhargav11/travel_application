package com.devcula.dao;
import com.devcula.bean.Hotel;
import com.devcula.entity.HotelEntity;
import com.devcula.resources.Factory;
import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
public class HotelDAO {
    public List<Hotel> checkAvailability(Hotel hotel) throws Exception {
        List<HotelEntity> all = JsonStore.readAll(JsonStore.HOTELS, new TypeToken<List<HotelEntity>>(){}.getType());
        Calendar tempDate = hotel.getCheckInDate();
        List<Hotel> resultList = new ArrayList<>();
        for (HotelEntity he : all) {
            if (!he.getCity().equals(hotel.getCity()) || !he.getRoomsType().equals(hotel.getRoomsType())) continue;
            Boolean available = Factory.createHotelService().checkBookingData(hotel.getCheckInDate(), hotel.getCheckOutDate(), he.getBookingData(), hotel.getQuantity());
            if (available) {
                Hotel temp = new Hotel();
                temp.setCheckInDate(tempDate); temp.setCheckOutDate(hotel.getCheckOutDate());
                temp.setCity(hotel.getCity()); temp.setHotelId(he.getHotelId());
                temp.setHotelName(he.getHotelName());
                if (hotel.getRoomsType().equals("standard")) temp.setPrice(Hotel.STANDARD);
                else temp.setPrice(Hotel.DELUXE);
                temp.setQuantity(hotel.getQuantity()); temp.setRating(he.getRating());
                temp.setRoomsType(hotel.getRoomsType()); temp.setTimesRated(he.getTimesRated());
                resultList.add(temp);
            }
        }
        if (resultList.isEmpty()) throw new Exception("Hotel.NO_HOTELS");
        return resultList;
    }
    public Boolean book(Hotel hotel) throws Exception {
        List<HotelEntity> all = JsonStore.readAll(JsonStore.HOTELS, new TypeToken<List<HotelEntity>>(){}.getType());
        for (HotelEntity he : all) {
            if (he.getHotelId().equals(hotel.getHotelId())) {
                String newData = Factory.createHotelService().updateRooms(hotel.getCheckInDate(), hotel.getCheckOutDate(), he.getBookingData(), hotel.getQuantity());
                he.setBookingData(newData);
                break;
            }
        }
        JsonStore.writeAll(JsonStore.HOTELS, all);
        return true;
    }
    public Hotel findHotels(Hotel hotel) throws Exception {
        List<HotelEntity> all = JsonStore.readAll(JsonStore.HOTELS, new TypeToken<List<HotelEntity>>(){}.getType());
        int standard = 0, deluxe = 0;
        for (HotelEntity he : all) {
            if (!he.getCity().equals(hotel.getCity())) continue;
            if ("standard".equals(he.getRoomsType())) standard++;
            else if ("deluxe".equals(he.getRoomsType())) deluxe++;
        }
        hotel.setHotelId(standard); hotel.setQuantity(deluxe);
        if (standard == 0 && deluxe == 0) throw new Exception("Hotel.NO_HOTELS");
        return hotel;
    }
    public List<Hotel> getAll() throws Exception {
        List<HotelEntity> all = JsonStore.readAll(JsonStore.HOTELS, new TypeToken<List<HotelEntity>>(){}.getType());
        List<Hotel> resultList = new ArrayList<>();
        for (HotelEntity he : all) {
            Hotel temp = new Hotel();
            temp.setHotelId(he.getHotelId()); temp.setHotelName(he.getHotelName());
            temp.setCity(he.getCity()); temp.setRating(he.getRating());
            temp.setTimesRated(he.getTimesRated());
            String roomType = he.getRoomsType() != null ? he.getRoomsType() : "standard";
            temp.setRoomsType(roomType);
            temp.setPrice("deluxe".equals(roomType) ? Hotel.DELUXE : Hotel.STANDARD);
            resultList.add(temp);
        }
        return resultList;
    }
}
