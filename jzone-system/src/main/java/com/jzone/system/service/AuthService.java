package com.jzone.system.service;

import com.jzone.system.dto.LoginDTO;
import com.jzone.system.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void logout();
}
