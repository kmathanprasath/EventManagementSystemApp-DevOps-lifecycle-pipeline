package com.maddy.EventREST.repo;

import com.maddy.EventREST.model.EventPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepo extends JpaRepository<EventPost, String> {
    List<EventPost> findByEventTitleContainingOrEventDescContaining(String eventTitle, String eventDesc);
}
