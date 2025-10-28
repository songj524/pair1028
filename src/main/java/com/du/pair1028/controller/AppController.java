package com.du.pair1028.controller;

import com.du.pair1028.dto.AppDto;
import com.du.pair1028.entity.App;
import com.du.pair1028.entity.User;
import com.du.pair1028.service.AppService;
import com.du.pair1028.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/apps")
public class AppController {

    private final AppService appService;
    private final UserService userService;

    // 모든 신청 내역 조회
    @GetMapping
    public String list(Model model) {
        model.addAttribute("apps", appService.findAll());
        return "apps/list";
    }

    // 과목 신청 폼
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("appDto", new AppDto());  // 새로운 DTO 객체를 폼에 전달
        return "apps/new";
    }

    // 과목 신청 처리
    @PostMapping
    public String create(@ModelAttribute AppDto appDto,
                         @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));
        appService.save(appDto.getSubject(), user);
        return "redirect:/apps";  // 신청 후 목록 페이지로 리다이렉트
    }

    // 과목 신청 상세 조회
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {
        App app = appService.findById(id)
                .orElseThrow(() -> new RuntimeException("신청 내역이 없습니다. id=" + id));
        model.addAttribute("app", app);

        // 작성자와 로그인 사용자 비교용
        boolean isAuthor = userDetails != null && app.getUser().getUsername().equals(userDetails.getUsername());
        model.addAttribute("isAuthor", isAuthor);

        return "apps/detail";
    }

    // 과목 신청 수정 폼
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model,
                           @AuthenticationPrincipal UserDetails userDetails) {
        App app = appService.findById(id)
                .orElseThrow(() -> new RuntimeException("신청 내역이 없습니다. id=" + id));

        if (!app.getUser().getUsername().equals(userDetails.getUsername())) {
            return "redirect:/apps/" + id;
        }

        // 기존 신청 내역을 수정하기 위한 DTO로 변환
        AppDto appDto = new AppDto();
        appDto.setSubject(app.getSubject());

        model.addAttribute("appDto", appDto);
        model.addAttribute("appId", id);
        return "apps/edit";
    }

    // 과목 신청 수정 처리
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute AppDto appDto,
                         @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        appService.update(id, appDto.getSubject(), currentUser);
        return "redirect:/apps/" + id;
    }

    // 과목 신청 삭제
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        appService.delete(id, currentUser);
        return "redirect:/apps";
    }
}
