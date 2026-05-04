package com.devcula.dao;
import com.devcula.bean.Train;
import com.devcula.entity.TrainEntity;
import com.devcula.json.TrainJson;
import com.devcula.resources.Factory;
import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
public class TrainDAO {
    public List<Train> checkAvailability(Train train) throws Exception {
        List<TrainEntity> all = JsonStore.readAll(JsonStore.TRAINS, new TypeToken<List<TrainEntity>>(){}.getType());
        List<Train> resultList = new ArrayList<>();
        for (TrainEntity te : all) {
            if (!te.getSource().equals(train.getSource()) || !te.getDestination().equals(train.getDestination())) continue;
            Train temp = new Train();
            temp.setArrival(te.getArrival()); temp.setDestination(train.getDestination());
            temp.setDeparture(te.getDeparture()); temp.setSource(train.getSource());
            temp.setTrainNumber(te.getTrainNumber()); temp.setTrainName(te.getTrainName());
            temp.setJourneyDate(train.getJourneyDate()); temp.setQuantity(train.getQuantity());
            temp.setTravelClass(train.getTravelClass());
            TrainJson bookingData = Factory.createTrainService().filterBookingData(train.getJourneyDate(), te.getBookingData());
            if (bookingData == null) throw new Exception("Train.BOOKING_NOT_STARTED");
            temp.setBookingDate(bookingData.getBookingDate());
            if (train.getTravelClass().equals("Sleeper") && bookingData.getSleeper() >= train.getQuantity()) {
                temp.setPrice(Train.SLEEPER); temp.setAvailableSeats(bookingData.getSleeper()); resultList.add(temp);
            } else if (train.getTravelClass().equals("ThirdAC") && bookingData.getThirdAC() >= train.getQuantity()) {
                temp.setPrice(Train.THIRDAC); temp.setAvailableSeats(bookingData.getThirdAC()); resultList.add(temp);
            } else if (train.getTravelClass().equals("SecondAC") && bookingData.getSecondAC() >= train.getQuantity()) {
                temp.setPrice(Train.SECONDAC); temp.setAvailableSeats(bookingData.getSecondAC()); resultList.add(temp);
            } else if (train.getTravelClass().equals("FirstAC") && bookingData.getFirstAC() >= train.getQuantity()) {
                temp.setPrice(Train.FIRSTAC); temp.setAvailableSeats(bookingData.getFirstAC()); resultList.add(temp);
            }
        }
        if (resultList.isEmpty()) throw new Exception("Train.NO_TRAINS");
        return resultList;
    }
    public Boolean book(Train train) throws Exception {
        List<TrainEntity> all = JsonStore.readAll(JsonStore.TRAINS, new TypeToken<List<TrainEntity>>(){}.getType());
        for (TrainEntity te : all) {
            if (te.getTrainNumber().equals(train.getTrainNumber())) {
                String newData = Factory.createTrainService().updateSeats(train.getJourneyDate(), te.getBookingData(), train.getTravelClass(), train.getQuantity());
                te.setBookingData(newData);
                break;
            }
        }
        JsonStore.writeAll(JsonStore.TRAINS, all);
        return true;
    }
    public List<Train> getAll() throws Exception {
        List<TrainEntity> all = JsonStore.readAll(JsonStore.TRAINS, new TypeToken<List<TrainEntity>>(){}.getType());
        List<Train> resultList = new ArrayList<>();
        String[] classes = {"Sleeper", "ThirdAC", "SecondAC", "FirstAC"};
        Double[] prices = {Train.SLEEPER, Train.THIRDAC, Train.SECONDAC, Train.FIRSTAC};
        for (int i = 0; i < all.size(); i++) {
            TrainEntity te = all.get(i);
            String tClass = classes[i % 4];
            Train temp = new Train();
            temp.setTrainNumber(te.getTrainNumber()); temp.setSource(te.getSource());
            temp.setDestination(te.getDestination()); temp.setArrival(te.getArrival());
            temp.setDeparture(te.getDeparture()); temp.setTrainName(te.getTrainName());
            temp.setTravelClass(tClass); temp.setPrice(prices[i % 4]);
            resultList.add(temp);
        }
        return resultList;
    }
}
