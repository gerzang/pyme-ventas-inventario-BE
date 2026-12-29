package com.pyme.backend.security;

import com.pyme.backend.entity.Role;
import com.pyme.backend.entity.User;
import com.pyme.backend.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername() {
        //Arrange
        User activeUser = User.builder()
                .email("ana@pyme.com")
                .passwordHash("hash")
                .role(Role.OWNER)
                .active(true).build();

        when(userRepository.findByEmail("ana@pyme.com")).thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("ana@pyme.com");

        assertThat(result.getUsername()).isEqualTo("ana@pyme.com");
        assertThat(result.isEnabled()).isTrue();
    }


    @Test
    void loadUserByUsername_whenUserIsInactive_returnsDisabledUser() {
        //Arrange
        User activeUser = User.builder()
                .email("ana@pyme.com")
                .passwordHash("hash")
                .role(Role.SELLER)
                .active(false).build();

        when(userRepository.findByEmail("ana@pyme.com")).thenReturn(Optional.of(activeUser));

        UserDetails result = userDetailsService.loadUserByUsername("ana@pyme.com");

        assertThat(result.getUsername()).isEqualTo("ana@pyme.com");
        assertThat(result.isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsername_whenNotFound_throwsUsernameNotFoundException() {


        when(userRepository.findByEmail("noexiste@pyme.com")).thenReturn(Optional.empty());




        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("noexiste@pyme.com")).
                isInstanceOf(UsernameNotFoundException.class);
    }
}