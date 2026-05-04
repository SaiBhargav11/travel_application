package com.devcula.dao;

import com.devcula.bean.Flight;
import com.devcula.entity.FlightEntity;
import com.devcula.json.FlightJson;
import com.devcula.resources.Factory;
import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO {

    public List<Flight> checkAvailability(Flight flight) throws Exception {
        List<FlightEntity> all = JsonStore.readAll(JsonStore.FLIGHTS, new TypeToken<List<FlightEntity>>(){}.getType());
        List<Flight> resultList = new ArrayList<>();
        for (FlightEntity fe : all) {
            if (!fe.getSource().equals(flight.getSource()) || !fe.getDestination().equals(flight.getDestination())) continue;
            Flight temp = new Flight();
            temp.setSource(flight.getSource()); temp.setDestination(flight.getDestination());
            temp.setJourneyDate(flight.getJourneyDate()); temp.setQuantity(flight.getQuantity());
            temp.setTravelClass(flight.getTravelClass());
            temp.setFlightNumber(fe.getFlightNumber()); temp.setArrival(fe.getArrival());
            temp.setDeparture(fe.getDeparture()); temp.setFlightName(fe.getFlightName());
            FlightJson bookingData = Factory.createFlightService().filterBookingData(flight.getJourneyDate(), fe.getBookingData());
            if (bookingData == null) throw new Exception("Flight.BOOKING_NOT_STARTED");
            temp.setBookingDate(bookingData.getBookingDate());
            if (flight.getTravelClass().equals("Economy") && bookingData.getEconomy() >= flight.getQuantity()) {
                temp.setPrice(Flight.ECONOMY); temp = Factory.createFlightService().calculatePrice(temp); resultList.add(temp);
            } else if (flight.getTravelClass().equals("BusinessClass") && bookingData.getBusinessClass() >= flight.getQuantity()) {
                temp.setPrice(Flight.BUSINESS); temp = Factory.createFlightService().calculatePrice(temp); resultList.add(temp);
            } else if (flight.getTravelClass().equals("FirstClass") && bookingData.getFirstClass() >= flight.getQuantity()) {
                temp.setPrice(Flight.FIRST); temp = Factory.createFlightService().calculatePrice(temp); resultList.add(temp);
            }
        }
        if (resultList.isEmpty()) throw new Exception("Flight.NO_FLIGHTS");
        return resultList;
    }

    public Boolean book(Flight flight) throws Exception {
        List<FlightEntity> all = JsonStore.readAll(JsonStore.FLIGHTS, new TypeToken<List<FlightEntity>>(){}.getType());
        for (FlightEntity fe : all) {
            if (fe.getFlightNumber().equals(flight.getFlightNumber())) {
                String newData = Factory.createFlightService().updateSeats(flight.getJourneyDate(), fe.getBookingData(), flight.getTravelClass(), flight.getQuantity());
                fe.setBookingData(newData);
                break;
            }
        }
        JsonStore.writeAll(JsonStore.FLIGHTS, all);
        return true;
    }

    public List<Flight> getAll() throws Exception {
        List<FlightEntity> all = JsonStore.readAll(JsonStore.FLIGHTS, new TypeToken<List<FlightEntity>>(){}.getType());
        List<Flight> resultList = new ArrayList<>();
        for (FlightEntity fe : all) {
            Flight temp = new Flight();
            temp.setFlightNumber(fe.getFlightNumber()); temp.setSource(fe.getSource());
            temp.setDestination(fe.getDestination()); temp.setArrival(fe.getArrival());
            temp.setDeparture(fe.getDeparture()); temp.setFlightName(fe.getFlightName());
            temp.setPrice(Flight.ECONOMY); temp.setTravelClass("Economy");
            resultList.add(temp);
        }
        return resultList;
    }
}
