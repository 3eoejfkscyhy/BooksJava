package com.books.spring.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.books.spring.models.Collection;

@Repository 
public interface CollectionRepository extends JpaRepository<Collection,Long> {
    
Optional<Collection> findByCollectionName(String collectionName);
Optional<Collection> findByCollectionID(Long collectionID);
 boolean existsByCollectionID(Long collectionID);
}