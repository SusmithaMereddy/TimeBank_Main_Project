package com.timebank.timebank_application.backend.service;

import com.timebank.timebank_application.backend.model.User;
import com.timebank.timebank_application.backend.repository.UserRepository;
import com.timebank.timebank_application.backend.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * This method is called by Spring Security to fetch user details.
     * The framework then uses these details to verify the password provided in the login request.
     *
     * @param username The username of the user to load.
     * @return A UserDetails object containing the user's credentials and authorities.
     * @throws UsernameNotFoundException if the user could not be found.
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Fetch the user from the database by their username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with username: " + username));

        // Convert the User entity into a UserDetails object that Spring Security can understand
        return UserDetailsImpl.build(user);
    }
}