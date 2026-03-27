package fit.hutech.quanlysach.services;

import fit.hutech.quanlysach.entities.Role;
import fit.hutech.quanlysach.entities.User;
import fit.hutech.quanlysach.repository.IRoleRepository;
import fit.hutech.quanlysach.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void save(User user) {
        // 1. Mã hóa mật khẩu trước khi lưu vào DB
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 2. Tìm quyền "USER" trong DB. Nếu chưa có thì tự động tạo mới!
        Role userRole = roleRepository.findByName("USER");
        if (userRole == null) {
            userRole = new Role();
            userRole.setName("USER");
            roleRepository.save(userRole);
        }

        // 3. Gán quyền "USER" cho tài khoản vừa đăng ký
        user.getRoles().add(userRole);

        // 4. Lưu tài khoản vào DB
        userRepository.save(user);
    }
}