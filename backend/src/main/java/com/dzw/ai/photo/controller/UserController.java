package com.dzw.ai.photo.controller;

import com.dzw.ai.photo.pojo.User;
import com.dzw.ai.photo.security.LoginUser;
import com.dzw.ai.photo.security.SecurityLoginHelper;
import com.dzw.ai.photo.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final SecurityLoginHelper securityLoginHelper;

    public UserController(UserService userService, SecurityLoginHelper securityLoginHelper) {
        this.userService = userService;
        this.securityLoginHelper = securityLoginHelper;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User user, HttpSession session) {
        User loginUser = userService.login(user);
        if (loginUser == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("账号或密码错误"));
        }

        setSession(session, loginUser);
        securityLoginHelper.login(session, LoginUser.fromUser(loginUser));

        Map<String, Object> map = successResponse("登录成功");
        map.put("data", userInfo(loginUser));
        return ResponseEntity.ok(map);
    }

    @GetMapping("/toUserMain")
    public ResponseEntity<Map<String, Object>> toUserMain(HttpSession session) {
        if (session.getAttribute("user") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录用户账号"));
        }

        Map<String, Object> map = successResponse("查询成功");
        map.put("id", session.getAttribute("userId"));
        map.put("username", session.getAttribute("userUsername"));
        map.put("email", session.getAttribute("userEmail"));
        return ResponseEntity.ok(map);
    }

    @PutMapping("/updateById")
    public ResponseEntity<Map<String, Object>> updateById(@RequestBody User user, HttpSession session) {
        if (session.getAttribute("user") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录用户账号"));
        }

        Integer id = (Integer) session.getAttribute("userId");
        user.setId(id);
        userService.updateById(user);

        session.setAttribute("userUsername", user.getUsername());
        session.setAttribute("userEmail", user.getEmail());

        Map<String, Object> map = successResponse("用户信息修改成功");
        map.put("id", id);
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        return ResponseEntity.ok(map);
    }

    private static Map<String, Object> successResponse(String message) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("success", true);
        map.put("message", message);
        return map;
    }

    private static Map<String, Object> errorResponse(String message) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("success", false);
        map.put("message", message);
        return map;
    }

    private static Map<String, Object> userInfo(User user) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        return map;
    }

    private void setSession(HttpSession session, User user) {
        session.setAttribute("user", user);
        session.setAttribute("userId", user.getId());
        session.setAttribute("userUsername", user.getUsername());
        session.setAttribute("userEmail", user.getEmail());
    }
}
