package com.example.usermanagement.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.usermanagement.dto.UserRequestDto;
import com.example.usermanagement.dto.UserResponseDto;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.ResourceNotFoundException;
import com.example.usermanagement.repository.UserRepository;
import com.example.usermanagement.service.UserService;
import java.util.stream.Collectors;


@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDto createUser(UserRequestDto dto){
        User user = User.builder().name(dto.getName())
                        .email(dto.getEmail())
                        .age(dto.getAge())
                        .build();
            
        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    @Override
    public UserResponseDto getUserById(Long id){
        User user =  getUserEntityById(id);

        return mapToResponse(user);
    }
    
    @Override
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
    }

    @Override
    public UserResponseDto updateUser(Long id, UserRequestDto dto){
        User existingUser = getUserEntityById(id);

        existingUser.setName(dto.getName()); 
        existingUser.setEmail(dto.getEmail()); 
        existingUser.setAge(dto.getAge());
        
        User updatedUser = userRepository.save(existingUser); 
        
        return mapToResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id){
        User user = getUserEntityById(id);
        userRepository.delete(user);
    }

    //Maps DTO to entity 
    private UserResponseDto mapToResponse(User user) {
    return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .age(user.getAge())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    //We are writing a private fetch method which can be reused everywhere : 
    private User getUserEntityById(Long id){
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
