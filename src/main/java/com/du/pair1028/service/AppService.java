package com.du.pair1028.service;

import com.du.pair1028.entity.App;
import com.du.pair1028.entity.User;
import com.du.pair1028.repository.AppRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppService {

    private final AppRepository appRepository;

    // 모든 신청 내역 조회
    public List<App> findAll() {
        return appRepository.findAll();
    }

    // 특정 사용자가 신청한 강의 목록 조회
    public List<App> findByUsername(String username) {
        return appRepository.findByUserUsername(username);
    }

    // 강의 신청 (과목명, 사용자 받기)
    public App save(String subject, User user) {
        App app = new App();  // 새로운 App 객체 생성
        app.setSubject(subject);  // 과목명 설정
        app.setUser(user);  // 신청자 설정
        return appRepository.save(app);  // DB에 저장
    }

    // 강의 신청 내역 수정 (작성자만 수정 가능)
    public App update(Long id, String subject, User currentUser) {
        App app = appRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("신청 내역이 없습니다. id=" + id));

        if (!app.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("작성자만 수정할 수 있습니다.");
        }

        app.setSubject(subject);
        return appRepository.save(app);  // 수정된 신청 내역 저장
    }

    // 강의 신청 내역 삭제 (작성자만 삭제 가능)
    public void delete(Long id, User currentUser) {
        App app = appRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("신청 내역이 없습니다. id=" + id));

        if (!app.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("작성자만 삭제할 수 있습니다.");
        }

        appRepository.delete(app);  // 신청 내역 삭제
    }

    // AppRepository에서 id로 조회하는 메서드 추가 (Optional 반환)
    public Optional<App> findById(Long id) {
        return appRepository.findById(id);
    }
}
