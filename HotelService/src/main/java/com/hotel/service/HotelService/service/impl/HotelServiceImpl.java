package com.hotel.service.HotelService.service.impl;

import com.hotel.service.HotelService.client.RatingDto;
import com.hotel.service.HotelService.entity.Hotel;
import com.hotel.service.HotelService.exception.ResourceNotFound;
import com.hotel.service.HotelService.payload.HotelRequest;
import com.hotel.service.HotelService.payload.HotelResponse;
import com.hotel.service.HotelService.repository.HotelRepository;
import com.hotel.service.HotelService.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.hotel.service.HotelService.client.RatingClient;
import java.util.*;
import java.util.stream.Collectors;

import java.util.List;
@Service
public class HotelServiceImpl implements HotelService {
    @Autowired
    private HotelRepository hotelRepository;
    @CacheEvict(value = {"hotels", "allHotels", "topHotels"}, allEntries = true)
    @Override
    public HotelResponse saveHotel(HotelRequest hotelRequest) {
        Hotel hotel = new Hotel();
        hotel.setHotelName(hotelRequest.getHotelName());
        hotel.setHotelLocation(hotelRequest.getHotelLocation());
        hotel.setHotelAbout(hotelRequest.getHotelAbout());
        return toResponse(hotelRepository.save(hotel));
    }
    @Cacheable(value = "allHotels")
    @Override
    public List<HotelResponse> getAllHotel() {
        return hotelRepository.findAll().stream().map(this::toResponse).toList();
    }
    @Cacheable(value = "hotels", key = "#hotelId")
    @Override
    public HotelResponse getHotelByHotelId(Integer hotelId) {
        Hotel hotel= hotelRepository.findById(hotelId).orElseThrow(()-> new ResourceNotFound("Hotel with id " + hotelId + " not found"));
        return toResponse(hotel);
    }

    private HotelResponse toResponse(Hotel hotel) {
        HotelResponse res = new HotelResponse();
        res.setHotelId(hotel.getHotelId());
        res.setHotelName(hotel.getHotelName());
        res.setHotelLocation(hotel.getHotelLocation());
        res.setHotelAbout(hotel.getHotelAbout());
        return res;
    }

    @Autowired
    private RatingClient ratingClient;

    @Cacheable(value = "topHotels")
    @Override
    public List<HotelResponse> getTopRatedHotels() {
        // 1. pull all ratings from RatingService via Feign
        List<RatingDto> ratings = ratingClient.getAllRatings();

        // 2. average rating per hotelId
        Map<Integer, Double> avgByHotel = ratings.stream()
                .filter(r -> r.getHotelId() != null && r.getRatingInStar() != null)
                .collect(Collectors.groupingBy(
                        RatingDto::getHotelId,
                        Collectors.averagingInt(RatingDto::getRatingInStar)));

        // 3. sort by avg desc, take top 5, map to HotelResponse
        return avgByHotel.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(5)
                .map(e -> hotelRepository.findById(e.getKey()).orElse(null))
                .filter(Objects::nonNull)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
