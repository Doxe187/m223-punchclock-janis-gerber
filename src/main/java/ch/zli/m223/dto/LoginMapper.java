package ch.zli.m223.dto;

import ch.zli.m223.model.User;


public class LoginMapper {

   public static User toUser(UserDto dto) {
         User user = new User();
          user.setId(dto.getId());
          user.setUsername(dto.getUsername());
          user.setPassword(dto.getPassword());
          return user;
    }
    

    public static UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setPassword(user.getPassword());
        return dto;
    }
}
