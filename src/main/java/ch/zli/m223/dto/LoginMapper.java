package ch.zli.m223.dto;

import ch.zli.m223.model.ApplicationUser;


public class LoginMapper {

    public static ApplicationUser toUser(UserDto dto) {
        ApplicationUser user = new ApplicationUser();
        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        return user;
    }

    public static UserDto toDto(ApplicationUser user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        return dto;
    }
}
