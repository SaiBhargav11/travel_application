package com.devcula.dao;

import com.devcula.resources.JsonStore;
import com.google.gson.reflect.TypeToken;
import java.util.List;

public class CityDAO {
    public static List<String> cities = null;

    public List<String> getCities() throws Exception {
        if (CityDAO.cities == null) {
            List<String> list = JsonStore.readAll(JsonStore.CITIES, new TypeToken<List<String>>(){}.getType());
            if (list == null || list.isEmpty())
                throw new Exception("City.NO_CITY_FOUND");
            CityDAO.cities = list;
        }
        return CityDAO.cities;
    }
}
