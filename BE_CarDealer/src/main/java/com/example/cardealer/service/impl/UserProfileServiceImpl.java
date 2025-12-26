package com.example.cardealer.service.impl;

import com.example.cardealer.model.UserProfile;
import com.example.cardealer.repository.UserProfileRepository;
import com.example.cardealer.service.UserProfileService;
import org.springframework.stereotype.Service;

@Service
public class UserProfileServiceImpl extends BaseServiceImpl<UserProfile, Long, UserProfileRepository> implements UserProfileService {
}
