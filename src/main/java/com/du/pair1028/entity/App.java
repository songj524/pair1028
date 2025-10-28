package com.du.pair1028.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class App {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //과목명
    @Column(nullable = false)
    private String subject;

//    //강의실
//    @Column(nullable = false)
//    private String room;
//
//    // 강의 요일
//    @Column(nullable = false)
//    private String dayofweek;

    // 신청자?
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
