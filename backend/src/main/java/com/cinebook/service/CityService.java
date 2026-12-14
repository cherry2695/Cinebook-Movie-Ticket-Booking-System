package com.cinebook.service;

import com.cinebook.dto.city.CityDto;
import com.cinebook.entity.City;
import com.cinebook.exception.ResourceNotFoundException;
import com.cinebook.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityRepository cityRepository;

    @Transactional(readOnly = true)
    public List<CityDto> getCities(String search) {
        List<City> cities = (search != null && !search.isBlank())
                ? cityRepository.findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(search.trim())
                : cityRepository.findAllByActiveTrueOrderByNameAsc();

        return cities.stream().map(CityService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CityDto getCityById(Long cityId) {
        City city = cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + cityId));
        return toDto(city);
    }

    public static CityDto toDto(City c) {
        return CityDto.builder()
                .id(c.getId())
                .name(c.getName())
                .state(c.getState())
                .regionGroup(c.getRegionGroup())
                .active(c.getActive())
                .build();
    }
}
