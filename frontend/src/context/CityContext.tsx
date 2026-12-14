import React, { createContext, useContext, useEffect, useState } from 'react';
import { cityTheatreApi } from '../api/cityTheatreApi';
import { City } from '../types';

interface CityContextValue {
  cities: City[];
  selectedCity: City | null;
  setSelectedCity: (city: City) => void;
  isCityModalOpen: boolean;
  setCityModalOpen: (open: boolean) => void;
  loading: boolean;
}

const CITY_STORAGE_KEY = 'cinebook_selected_city';
const CityContext = createContext<CityContextValue | undefined>(undefined);

export const CityProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [cities, setCities] = useState<City[]>([]);
  const [selectedCity, setSelectedCityState] = useState<City | null>(null);
  const [isCityModalOpen, setCityModalOpen] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    cityTheatreApi
      .getCities()
      .then((list) => {
        if (!active) return;
        setCities(list);
        const savedName = localStorage.getItem(CITY_STORAGE_KEY);
        const matched =
          list.find((c) => c.name.toLowerCase() === (savedName || 'Hyderabad').toLowerCase()) ||
          list.find((c) => c.name.toLowerCase() === 'hyderabad') ||
          list[0] ||
          null;
        setSelectedCityState(matched);
      })
      .catch(() => {})
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const setSelectedCity = (city: City) => {
    setSelectedCityState(city);
    localStorage.setItem(CITY_STORAGE_KEY, city.name);
    setCityModalOpen(false);
  };

  return (
    <CityContext.Provider
      value={{
        cities,
        selectedCity,
        setSelectedCity,
        isCityModalOpen,
        setCityModalOpen,
        loading,
      }}
    >
      {children}
    </CityContext.Provider>
  );
};

export const useCity = () => {
  const ctx = useContext(CityContext);
  if (!ctx) throw new Error('useCity must be used inside CityProvider');
  return ctx;
};
