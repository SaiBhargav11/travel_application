package com.devcula.dao;
import com.devcula.bean.Bus;
import com.devcula.entity.BusEntity;
import com.devcula.json.BusJson;
import com.devcula.resources.Factory;
import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
public class BusDAO {
    public List<Bus> checkAvailability(Bus bus) throws Exception {
        List<BusEntity> all = JsonStore.readAll(JsonStore.BUSES, new TypeToken<List<BusEntity>>(){}.getType());
        List<Bus> resultList = new ArrayList<>();
        for (BusEntity be : all) {
            if (!be.getSource().equals(bus.getSource()) || !be.getDestination().equals(bus.getDestination()) || !be.getBusType().equals(bus.getTravelClass())) continue;
            Bus temp = new Bus();
            temp.setArrival(be.getArrival()); temp.setDestination(bus.getDestination());
            temp.setDeparture(be.getDeparture()); temp.setSource(bus.getSource());
            temp.setBusNumber(be.getBusNumber()); temp.setBusName(be.getBusName());
            temp.setJourneyDate(bus.getJourneyDate()); temp.setQuantity(bus.getQuantity());
            temp.setTravelClass(bus.getTravelClass());
            BusJson bookingData = Factory.createBusService().filterBookingData(bus.getJourneyDate(), be.getBookingData());
            if (bookingData == null) throw new Exception("Bus.BOOKING_NOT_STARTED");
            temp.setBookingDate(bookingData.getBookingDate());
            if (bookingData.getSeats() >= bus.getQuantity()) {
                if (bus.getTravelClass().equals("AC")) temp.setPrice(Bus.AC);
                else temp.setPrice(Bus.NONAC);
                temp.setAvailableSeats(bookingData.getSeats());
                resultList.add(temp);
            }
        }
        if (resultList.isEmpty()) throw new Exception("Bus.NO_BUSES");
        return resultList;
    }
    public Boolean book(Bus bus) throws Exception {
        List<BusEntity> all = JsonStore.readAll(JsonStore.BUSES, new TypeToken<List<BusEntity>>(){}.getType());
        for (BusEntity be : all) {
            if (be.getBusNumber().equals(bus.getBusNumber())) {
                String newData = Factory.createBusService().updateSeats(bus.getJourneyDate(), be.getBookingData(), bus.getQuantity());
                be.setBookingData(newData);
                break;
            }
        }
        JsonStore.writeAll(JsonStore.BUSES, all);
        return true;
    }
    public List<Bus> getAll() throws Exception {
        List<BusEntity> all = JsonStore.readAll(JsonStore.BUSES, new TypeToken<List<BusEntity>>(){}.getType());
        List<Bus> resultList = new ArrayList<>();
        for (BusEntity be : all) {
            Bus temp = new Bus();
            temp.setBusNumber(be.getBusNumber()); temp.setSource(be.getSource());
            temp.setDestination(be.getDestination()); temp.setArrival(be.getArrival());
            temp.setDeparture(be.getDeparture()); temp.setBusName(be.getBusName());
            String busType = be.getBusType() != null ? be.getBusType() : "NonAC";
            temp.setTravelClass(busType);
            temp.setPrice("AC".equals(busType) ? Bus.AC : Bus.NONAC);
            resultList.add(temp);
        }
        return resultList;
    }
}
