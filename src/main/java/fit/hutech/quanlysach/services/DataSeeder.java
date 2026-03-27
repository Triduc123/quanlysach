package fit.hutech.quanlysach.services; // Đổi lại package nếu bạn để ở thư mục khác

import fit.hutech.quanlysach.entities.Role;
import fit.hutech.quanlysach.entities.User;
import fit.hutech.quanlysach.repository.IRoleRepository;
import fit.hutech.quanlysach.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        // 1. Kiểm tra và tạo quyền USER mặc định
        Role userRole = roleRepository.findByName("USER");
        if (userRole == null) {
            userRole = new Role();
            userRole.setName("USER");
            roleRepository.save(userRole);
        }

        // 2. Kiểm tra và tạo quyền ADMIN
        Role adminRole = roleRepository.findByName("ROLE_ADMIN");
        if (adminRole == null) {
            adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);
        }

        // 3. Tự động tạo một tài khoản ADMIN mặc định (Nếu chưa có)
        // Bạn nhớ kiểm tra xem trong IUserRepository có hàm findByUsername chưa nhé,
        // thường là có rồi vì nó dùng cho đăng nhập.
        User adminUser = userRepository.findByUsername("admin");
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("123456")); // Mật khẩu là 123456
            adminUser.setName("Quản Trị Viên");
            adminUser.setEmail("admin@Tiệm sách nhà kai.vn");

            // Gán quyền ADMIN cho tài khoản này
            adminUser.getRoles().add(adminRole);
            userRepository.save(adminUser);

            System.out.println("✅ ĐÃ TẠO THÀNH CÔNG TÀI KHOẢN ADMIN (admin / 123456)");
        }
    }
}