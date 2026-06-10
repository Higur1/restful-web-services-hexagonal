package io.github.higur.restful_web_services.infrastructure.user.persistence.repositories;

import io.github.higur.restful_web_services.domain.user.entities.User;
import io.github.higur.restful_web_services.domain.user.repositories.UserRepository;
import io.github.higur.restful_web_services.domain.shared.pagination.PageRequest;
import io.github.higur.restful_web_services.domain.shared.pagination.PageResult;
import io.github.higur.restful_web_services.infrastructure.user.persistence.mapper.UserEntityMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final SpringUserRepository repository;

    public UserRepositoryImpl(SpringUserRepository repository){
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        var entity = UserEntityMapper.toEntity(user);
        var saved = repository.save(entity);
        return UserEntityMapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id).map(UserEntityMapper::toDomain);
    }

    @Override
    public PageResult<User> findAll(PageRequest pageRequest) {
        var pageable = org.springframework.data.domain.PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        var page = repository.findAllByActiveTrue(pageable);
        var content = page.getContent().stream()
                .map(UserEntityMapper::toDomain)
                .toList();
        return new PageResult<>(content, pageRequest.getPage(), pageRequest.getSize(), page.getTotalElements());
    }

    @Override
    public void deactivate(Long id){
        repository.deactivate(id);
    }

    @Override
    public void activate(Long id){
        repository.activate(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(UserEntityMapper::toDomain);
    }
}
