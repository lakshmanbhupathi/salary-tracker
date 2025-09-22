package com.lakshman.salary_tracker.config;

import com.lakshman.salary_tracker.entity.User;
import com.lakshman.salary_tracker.service.UserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    
    private final UserService userService;
    
    public CustomOAuth2UserService(UserService userService) {
        this.userService = userService;
    }
    
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String googleId = (String) attributes.get("sub");
        String profilePictureUrl = (String) attributes.get("picture");
        
        // Create or update user
        User user = userService.createOrUpdateUser(email, name, googleId, profilePictureUrl);
        
        return new CustomOAuth2User(oauth2User, user);
    }
}
