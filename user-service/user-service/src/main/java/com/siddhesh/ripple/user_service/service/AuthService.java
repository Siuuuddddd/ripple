package com.siddhesh.ripple.user_service.service;

import com.siddhesh.ripple.user_service.dto.LoginDto;
import com.siddhesh.ripple.user_service.dto.SignUpDto;
import com.siddhesh.ripple.user_service.dto.UserDto;
import com.siddhesh.ripple.user_service.entities.User;
import com.siddhesh.ripple.user_service.exception.BadRequestException;
import com.siddhesh.ripple.user_service.exception.ResourceNotFoundException;
import com.siddhesh.ripple.user_service.repository.UserRepository;
import com.siddhesh.ripple.user_service.utils.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final ModelMapper modelMapper;

    public UserDto signUp(SignUpDto signUpDto) {

        boolean exists = userRepository.findByEmail(signUpDto.getEmail()).isPresent();
        if (exists) {
            throw new BadRequestException("user already exists");
        }

        User user = modelMapper.map(signUpDto, User.class);
        user.setPassword(PasswordUtil.hashPassword(signUpDto.getPassword()));

        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserDto.class);
    }

    public String login(LoginDto loginDto) {
        User user = userRepository.findByEmail(loginDto.getEmail()).orElseThrow(
                () -> new ResourceNotFoundException("user not found with email: " + loginDto.getEmail())
        );
        boolean isPasswordMatch = PasswordUtil.checkPassword(loginDto.getPassword(), user.getPassword());
        if (!isPasswordMatch) {
            throw new BadRequestException("Incorrect password");
        }
        return  jwtService.generateAccessToken(user);
    }
}
