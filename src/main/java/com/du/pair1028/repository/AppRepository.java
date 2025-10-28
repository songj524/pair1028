package com.du.pair1028.repository;

import com.du.pair1028.entity.App;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface AppRepository extends JpaRepository<App, Long> {
    // 작성자 이름으로 신청한 강의 목록 조회
    List<App> findByUserUsername(String username);
}
