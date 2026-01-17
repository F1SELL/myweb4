package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaderBoard {
    private Long userId;
    private String name;
    private Long hitCount;
}