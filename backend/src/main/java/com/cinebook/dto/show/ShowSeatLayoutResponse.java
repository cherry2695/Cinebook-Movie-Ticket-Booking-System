package com.cinebook.dto.show;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ShowSeatLayoutResponse {
    private ShowDto show;
    private List<ShowSeatDto> seats;
}
