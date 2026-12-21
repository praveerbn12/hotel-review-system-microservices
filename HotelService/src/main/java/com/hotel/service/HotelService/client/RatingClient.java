
package com.hotel.service.HotelService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@FeignClient(name = "RATINGSERVICE")
public interface RatingClient {
    @GetMapping("/api/rating/allRating")
    List<RatingDto> getAllRatings();
}