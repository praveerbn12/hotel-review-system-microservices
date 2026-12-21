package com.hotel.service.HotelService.client;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RatingDto {
    private Integer hotelId;
    private Integer ratingInStar;
}