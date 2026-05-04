package com.devcula.resources;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import com.devcula.entity.BusEntity;
import com.devcula.entity.CabEntity;
import com.devcula.entity.FlightEntity;
import com.devcula.entity.HotelEntity;
import com.devcula.entity.TrainEntity;
import com.devcula.entity.CityEntity;
import com.devcula.json.BusJson;
import com.devcula.json.CabJson;
import com.devcula.json.FlightJson;
import com.devcula.json.HotelJson;
import com.devcula.json.TrainJson;

public class DatabaseSeeder {

	public static void main(String[] args) {
		SessionFactory factory = null;
		Session session = null;
		try {
			System.out.println("Starting Database Seeding...");
			factory = HibernateUtility.createSessionFactory();
			session = factory.openSession();
			session.getTransaction().begin();

			// Generate Booking Data for 2 months
			String flightData = FlightJson.generateData(2);
			String trainData = TrainJson.generateData(2);
			String busData = BusJson.generateData(2);
			String cabData = CabJson.generateData(2);
			String hotelData = HotelJson.generateData(2);

            String[] cities = {"Pune", "Mumbai", "Delhi", "Bangalore", "Chennai"};
			
            // Seed Cities
            for (String city : cities) {
                CityEntity ce = new CityEntity();
                ce.setCity(city);
                session.saveOrUpdate(ce);
            }

			// Seed Flights
			int flightCounter = 1000;
			for (int i = 0; i < cities.length; i++) {
				for (int j = 0; j < cities.length; j++) {
					if (i != j) {
						FlightEntity fe = new FlightEntity();
						fe.setFlightNumber(flightCounter++);
						fe.setSource(cities[i]);
						fe.setDestination(cities[j]);
						fe.setArrival("10:00 AM");
						fe.setDeparture("08:00 AM");
						fe.setFlightName("AirLetsGo " + cities[i].substring(0,2) + "-" + cities[j].substring(0,2));
						fe.setBookingData(flightData);
						session.saveOrUpdate(fe);
					}
				}
			}

			// Seed Trains
			int trainCounter = 2000;
			for (int i = 0; i < cities.length; i++) {
				for (int j = 0; j < cities.length; j++) {
					if (i != j) {
						TrainEntity te = new TrainEntity();
						te.setTrainNumber(trainCounter++);
						te.setSource(cities[i]);
						te.setDestination(cities[j]);
						te.setArrival("06:00 PM");
						te.setDeparture("10:00 AM");
						te.setTrainName("LetsGo Express " + cities[i].substring(0,2) + "-" + cities[j].substring(0,2));
						te.setBookingData(trainData);
						session.saveOrUpdate(te);
					}
				}
			}

			// Seed Buses
			int busCounter = 3000;
			String[] busTypes = {"AC", "NONAC"};
			for (int i = 0; i < cities.length; i++) {
				for (int j = 0; j < cities.length; j++) {
					if (i != j) {
						for (String type : busTypes) {
							BusEntity be = new BusEntity();
							be.setBusNumber(busCounter++);
							be.setSource(cities[i]);
							be.setDestination(cities[j]);
							be.setArrival("05:00 AM");
							be.setDeparture("09:00 PM");
							be.setBusName("LetsGo Travels " + type);
							be.setBusType(type);
							be.setBookingData(busData);
							session.saveOrUpdate(be);
						}
					}
				}
			}

			// Seed Cabs
			int cabCounter = 4000;
			String[] cabTypes = {"hatchback", "sedan", "suv"};
			for (String city : cities) {
				for (String type : cabTypes) {
					for (int k = 1; k <= 2; k++) {
						CabEntity ce = new CabEntity();
						ce.setCabNumber(String.valueOf(cabCounter++));
						ce.setCity(city);
						ce.setCarType(type);
						ce.setDriverName("Driver " + k + " (" + city + ")");
						ce.setCabName("LetsGo Cab " + type.toUpperCase());
						ce.setBookingData(cabData);
						session.saveOrUpdate(ce);
					}
				}
			}

			// Seed Hotels
			int hotelCounter = 5000;
			String[] roomTypes = {"standard", "deluxe"};
			for (String city : cities) {
				for (int h = 1; h <= 3; h++) {
					for (String type : roomTypes) {
						HotelEntity he = new HotelEntity();
						he.setHotelId(hotelCounter++);
						he.setCity(city);
						he.setHotelName("LetsGo Premium " + h + " " + city);
						he.setRating(3.5 + (h * 0.5));
						he.setRoomsType(type);
						he.setTimesRated(Double.valueOf(100 + (h * 50)));
						he.setBookingData(hotelData);
						session.saveOrUpdate(he);
					}
				}
			}

			session.getTransaction().commit();
			System.out.println("Database Seeding Completed Successfully!");
		} catch (Exception e) {
			if (session != null && session.getTransaction() != null) {
				session.getTransaction().rollback();
			}
			e.printStackTrace();
		} finally {
			if (session != null) {
				session.close();
			}
			if (factory != null) {
				factory.close();
			}
		}
	}
}
