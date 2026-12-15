package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端账号创建接口
 *
 * 这就是管理端的「注册」入口：由已登录的管理员在后台新增一个员工账号。
 * 和用户端的自助注册不同 —— 管理端不允许自己注册自己，
 * 只能由已有管理员开通，这是权限上的基本要求。
 *
 * 这个接口需要令牌（不在 excludePathPatterns 里），
 * 所以它也顺带演示了「带令牌才能调用受保护接口」。
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * 新增员工账号
     *
     * 请求体示例：
     * {
     *   "username": "wangwu",
     *   "password": "123456",
     *   "name": "王五",
     *   "phone": "13800000002",
     *   "role": "EMPLOYEE"
     * }
     */
    @PostMapping("/employee")
    public Result<Void> save(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.success("账号创建成功", null);
    }

    /**
     * 按 ID 查询员工 —— @PathVariable 演示
     *
     * 请求：GET /admin/employee/3
     * 这里的 3 是 URL 路径的一部分，对应 @PathVariable Long id；
     * 不是 ?id=3 那种查询参数（那是下一条 @RequestParam 的用法）。
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        // 查不到不算异常：仍返回成功，data 为 null，让调用方自己判断
        return Result.success(employeeService.getById(id));
    }

    /**
     * 带可选条件的员工列表
     *
     * 请求：GET /admin/employees?name=管理&status=1
     * name、status 都可以不传，也可以只传一个（四种组合都能查）。
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(@RequestParam(required = false) String name,
                                       @RequestParam(required = false) Integer status) {
        return Result.success(employeeService.list(name, status));
    }

    /**
     * 批量停用员工账号
     *
     * 请求：PUT /admin/employees/disable，请求体是 id 数组，如 [2, 3]
     * 返回实际被停用的账号数量。
     */
    @PutMapping("/employees/disable")
    public Result<Integer> disable(@RequestBody List<Long> ids) {
        return Result.success("批量停用成功", employeeService.disable(ids));
    }

    /**
     * 按姓名模糊查询 —— @RequestParam 演示
     *
     * 请求：GET /admin/employee/search?name=王
     * name 出现在问号后面，对应 @RequestParam String name。
     */
    @GetMapping("/employee/search")
    public Result<List<Employee>> searchByName(@RequestParam String name) {
        return Result.success(employeeService.searchByName(name));
    }

    /**
     * 读取请求头 —— @RequestHeader 演示
     *
     * 请求：GET /admin/employee/header，请求头里带 token。
     * Controller 直接从请求头里把 token 取出来，看看它有多长、开头是什么。
     */
    @GetMapping("/employee/header")
    public Result<Map<String, Object>> readHeader(
            @RequestHeader("token") String token,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("tokenLength", token.length());
        map.put("tokenPrefix", token.substring(0, Math.min(token.length(), 20)) + "...");
        map.put("userAgent", userAgent);
        return Result.success("请求头读取成功", map);
    }
}
