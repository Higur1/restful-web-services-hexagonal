package io.github.higur.restful_web_services.infrastructure.user.persistence.mapper;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity;

public class UserEntityMapper {

    public static UserEntity toEntity(User user){
        return new UserEntity(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPassword(),
                user.getPhone(),
                user.getBirthDate(),
                user.getRole(),
                user.isActive()
        );
    }

    public static User toDomain(UserEntity entity){
        return User.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getPassword(),
                entity.getPhone(),
                entity.getBirthDate(),
                entity.getRole(),
                entity.isActivate()
        );
    }
}
