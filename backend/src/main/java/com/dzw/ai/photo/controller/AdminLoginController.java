package com.dzw.ai.photo.controller;

import com.dzw.ai.photo.pojo.User;
import com.dzw.ai.photo.pojo.admin;
import com.dzw.ai.photo.security.LoginUser;
import com.dzw.ai.photo.security.SecurityLoginHelper;
import com.dzw.ai.photo.service.UserService;
import com.dzw.ai.photo.service.adminLoginService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequestMapping("/api")
public class AdminLoginController {
    private final adminLoginService adminLoginService;
    private final UserService userService;
    private final SecurityLoginHelper securityLoginHelper;

    public AdminLoginController(adminLoginService adminLoginService,
                                UserService userService,
                                SecurityLoginHelper securityLoginHelper) {
        this.adminLoginService = adminLoginService;
        this.userService = userService;
        this.securityLoginHelper = securityLoginHelper;
    }

    @PostMapping("/adminLogin")
    public ResponseEntity<Map<String, Object>> adminLogin(@RequestBody admin admin, HttpSession session) {
        admin loginAdmin = adminLoginService.Loginadmin(admin);
        if (loginAdmin == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("账号或密码错误"));
        }

        setSession(session, loginAdmin);
        securityLoginHelper.login(session, LoginUser.fromAdmin(loginAdmin));

        Map<String, Object> map = successResponse("登录成功");
        map.put("data", adminInfo(loginAdmin));
        return ResponseEntity.ok(map);
    }

    @GetMapping("/adminLogin/all")
    public ResponseEntity<Map<String, Object>> getAllUsers(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录管理员账号"));
        }

        List<User> allUsers = userService.selectAllUsers();
        Map<String, Object> map = successResponse("查询成功");
        map.put("data", allUsers);
        return ResponseEntity.ok(map);
    }

    @PutMapping("/updateById")
    public ResponseEntity<Map<String, Object>> updateById(@RequestBody admin admin, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录管理员账号"));
        }

        Integer id = (Integer) session.getAttribute("adminId");
        admin.setId(id);

        adminLoginService.updateById(admin);
        session.setAttribute("username", admin.getUsername());
        session.setAttribute("email", admin.getEmail());

        Map<String, Object> map = successResponse("管理员信息修改成功");
        map.put("id", id);
        map.put("username", admin.getUsername());
        map.put("email", admin.getEmail());
        return ResponseEntity.ok(map);
    }

    @PostMapping("/insert")
    public ResponseEntity<Map<String, Object>> insertAdmin(@RequestBody admin admin) {
        adminLoginService.insertAdmin(admin);
        return ResponseEntity.ok(successResponse("管理员添加成功"));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> deleteAdmin(@RequestParam Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录管理员账号"));
        }

        adminLoginService.deleteAdmin(id);

        if (id.equals(session.getAttribute("adminId"))) {
            SecurityContextHolder.clearContext();
            session.invalidate();
        }

        return ResponseEntity.ok(successResponse("管理员删除成功"));
    }

    @PostMapping("/adminLogin/insert")
    public ResponseEntity<Map<String, Object>> insertUser(@RequestBody User user, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录管理员账号"));
        }

        userService.insertUser(user);
        return ResponseEntity.ok(successResponse("用户添加成功"));
    }

    @DeleteMapping("/adminLogin/delete")
    public ResponseEntity<Map<String, Object>> deleteUser(@RequestParam Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录管理员账号"));
        }

        userService.deleteUser(id);
        return ResponseEntity.ok(successResponse("用户删除成功"));
    }

    @GetMapping("/toAdminMain")
    public ResponseEntity<Map<String, Object>> adminToSession(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(UNAUTHORIZED).body(errorResponse("请先登录管理员账号"));
        }

        Map<String, Object> map = successResponse("查询成功");
        map.put("id", session.getAttribute("adminId"));
        map.put("username", session.getAttribute("username"));
        map.put("email", session.getAttribute("email"));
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

    private static Map<String, Object> adminInfo(admin admin) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("id", admin.getId());
        map.put("username", admin.getUsername());
        map.put("email", admin.getEmail());
        return map;
    }

    private void setSession(HttpSession session, admin admin) {
        session.setAttribute("admin", admin);
        session.setAttribute("adminId", admin.getId());
        session.setAttribute("id", admin.getId());
        session.setAttribute("username", admin.getUsername());
        session.setAttribute("email", admin.getEmail());
    }
}
