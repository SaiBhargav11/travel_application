package com.devcula.dao;
import com.devcula.bean.Cab;
import com.devcula.bean.Hotel;
import com.devcula.entity.CabEntity;
import com.devcula.entity.PlaceEntity;
import com.devcula.json.CabJson;
import com.devcula.resources.Factory;
import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
public class CabDAO {
    public List<String> fetchPlaces(Hotel hotel) throws Exception {
        List<PlaceEntity> all = JsonStore.readAll(JsonStore.PLACES, new TypeToken<List<PlaceEntity>>(){}.getType());
        List<String> result = new ArrayList<>();
        for (PlaceEntity pe : all) {
            if (pe.getCity().equals(hotel.getCity())) result.add(pe.getPlace());
        }
        if (result.isEmpty()) throw new Exception("City.NO_PLACES");
        return result;
    }
    public List<Cab> checkAvailability(Cab cab) throws Exception {
        List<CabEntity> all = JsonStore.readAll(JsonStore.CABS, new TypeToken<List<CabEntity>>(){}.getType());
        List<Cab> resultList = new ArrayList<>();
        for (CabEntity ce : all) {
            if (!ce.getCity().equals(cab.getCity()) || !ce.getCarType().equals(cab.getCarType())) continue;
            Cab temp = new Cab();
            temp.setSource(cab.getSource()); temp.setDestination(cab.getDestination());
            temp.setJourneyDate(cab.getJourneyDate()); temp.setCarType(cab.getCarType());
            temp.setCabNumber(ce.getCabNumber()); temp.setDriverName(ce.getDriverName());
            temp.setCabName(ce.getCabName()); temp.setCity(cab.getCity());
            CabJson bookingData = Factory.createCabService().filterBookingData(cab.getJourneyDate(), ce.getBookingData());
            if (bookingData == null) throw new Exception("Cab.BOOKING_NOT_STARTED");
            temp.setBookingDate(bookingData.getBookingDate());
            if (cab.getCarType().equals("hatchback") && bookingData.getCabs() >= 1) {
                temp.setPrice(Cab.HATCHBACK); resultList.add(temp);
            } else if (cab.getCarType().equals("sedan") && bookingData.getCabs() >= 1) {
                temp.setPrice(Cab.SEDAN); resultList.add(temp);
            } else if (cab.getCarType().equals("suv") && bookingData.getCabs() >= 1) {
                temp.setPrice(Cab.SUV); resultList.add(temp);
            }
        }
        if (resultList.isEmpty()) throw new Exception("Cab.NO_CABS");
        return resultList;
    }
    public Boolean book(Cab cab) throws Exception {
        List<CabEntity> all = JsonStore.readAll(JsonStore.CABS, new TypeToken<List<CabEntity>>(){}.getType());
        for (CabEntity ce : all) {
            if (ce.getCabNumber().equals(cab.getCabNumber())) {
                String newData = Factory.createCabService().updateSeats(cab.getJourneyDate(), ce.getBookingData());
                ce.setBookingData(newData);
                break;
            }
        }
        JsonStore.writeAll(JsonStore.CABS, all);
        return true;
    }
    public List<Cab> getAll() throws Exception {
        List<CabEntity> all = JsonStore.readAll(JsonStore.CABS, new TypeToken<List<CabEntity>>(){}.getType());
        List<Cab> resultList = new ArrayList<>();
        for (CabEntity ce : all) {
            Cab temp = new Cab();
            temp.setCabNumber(ce.getCabNumber()); temp.setDriverName(ce.getDriverName());
            temp.setCabName(ce.getCabName()); temp.setCity(ce.getCity());
            String carType = ce.getCarType() != null ? ce.getCarType() : "hatchback";
            temp.setCarType(carType);
            if ("sedan".equals(carType)) temp.setPrice(Cab.SEDAN);
            else if ("suv".equals(carType)) temp.setPrice(Cab.SUV);
            else temp.setPrice(Cab.HATCHBACK);
            resultList.add(temp);
        }
        return resultList;
    }
}
