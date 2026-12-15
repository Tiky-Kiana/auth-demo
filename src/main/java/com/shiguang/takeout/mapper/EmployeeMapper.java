package com.shiguang.takeout.mapper;

import com.shiguang.takeout.entity.Employee;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 员工账号数据访问
 *
 * MyBatis 的写法：接口只声明方法，SQL 写在 resources/mapper/EmployeeMapper.xml 里。
 * 两者的对应关系靠「namespace = 接口全限定名」+「id = 方法名」。
 *
 * @Param("username") 的作用：把参数以 username 这个名字传给 XML 里的 #{username}。
 * 单个参数时可以省略，多个参数时必须加，否则 XML 里只能用 param1/param2。
 */
public interface EmployeeMapper {

    /** 按登录账号查（登录的第一步） */
    Employee getByUsername(@Param("username") String username);

    /** 按 id 查（拿到令牌后查当前登录人信息） */
    Employee getById(@Param("id") Long id);

    /** 按姓名模糊查询，用于演示 @RequestParam（查询参数） */
    List<Employee> listByName(@Param("name") String name);

    /** 带可选条件的列表：name 模糊、status 精确，两个条件都可传可不传 */
    List<Employee> list(@Param("name") String name, @Param("status") Integer status);

    /** 批量停用：把 ids 里所有账号的 status 改成 0，返回受影响行数 */
    int disableByIds(@Param("ids") List<Long> ids);

    /** 新增账号，注册时把 BCrypt 哈希写进去 */
    int insert(Employee employee);

    /** 动态更新，只更新传了值的字段（改密码时只传 id + password） */
    int update(Employee employee);

    /** 统计同名账号数量，用于注册时的账号查重 */
    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);
}
