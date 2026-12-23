package com.miguel.librarybookings.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.miguel.librarybookings.model.Member;

public class InMemoryMemberRepository implements MemberRepository {

    private Map<Long, Member> members = new LinkedHashMap<>();

    @Override
    public void save(Member entity) {
        members.put(entity.id(), entity);
    }

    @Override
    public List<Member> findAll() {
        return List.copyOf(members.values());
    }

    @Override
    public Optional<Member> findById(Long id) {
        return Optional.ofNullable(members.get(id));
    }

}
