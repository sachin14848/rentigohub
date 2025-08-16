package com.rentigohub.common.repo;

import com.rentigohub.common.entity.SoftDeletableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface SoftDeleteRepository<T extends SoftDeletableEntity, ID> extends JpaRepository<T, ID> {
    @Override
    @Query("SELECT e FROM #{#entityName} e WHERE e.isDeleted = false")
    List<T> findAll();

    @Override
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = ?1 AND e.isDeleted = false")
    Optional<T> findById(ID id);

    @Override
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.isDeleted = false")
    long count();

    @Override
    default void delete(T entity) {
        entity.softDelete();
        save(entity);
    }

    @Override
    default void deleteById(ID id) {
        findById(id).ifPresent(entity -> {
            entity.softDelete();
            save(entity);
        });
    }

    @Query("SELECT e FROM #{#entityName} e WHERE e.isDeleted = true")
    List<T> findAllDeleted();

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.isDeleted = false, e.deletedAt = null WHERE e.id = ?1")
    void restoreById(ID id);
}
