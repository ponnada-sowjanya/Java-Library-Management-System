package com.library.dao;

import com.library.model.Member;
import java.util.List;
import java.util.Optional;

public interface MemberDao {
    Member save(Member member) throws Exception;
    Optional<Member> findById(int id) throws Exception;
    Optional<Member> findByEmail(String email) throws Exception;
    List<Member> findAll() throws Exception;
    boolean delete(int id) throws Exception;
}
