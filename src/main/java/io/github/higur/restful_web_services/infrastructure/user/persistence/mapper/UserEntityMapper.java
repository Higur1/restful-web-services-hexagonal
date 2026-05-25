package io.github.higur.restful_web_services.infrastructure.user.persistence.mapper;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.infrastructure.user.persistence.entities.UserEntity.UserEntity;

public class UserEntityMapper {

    public static UserEntity toEntity(User user){
        return new UserEntity(user.getId(), user.getName(), user.getEmail(), user.getBirthDate());
    }

    public static User toDomain(UserEntity entity){
        return User.reconstitute(entity.getId(), entity.getName(), entity.getEmail(), entity.getBirthDate());
    }
}
