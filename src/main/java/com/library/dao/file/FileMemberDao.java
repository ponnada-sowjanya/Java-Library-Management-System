package com.library.dao.file;

import com.library.dao.MemberDao;
import com.library.model.Member;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class FileMemberDao implements MemberDao {
    private final Path filePath;

    // CSV header: id,name,email,phone,joined_on,active
    public FileMemberDao(String file) {
        this.filePath = Paths.get(file);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            if (filePath.getParent() != null && Files.notExists(filePath.getParent())) {
                Files.createDirectories(filePath.getParent());
            }
            if (Files.notExists(filePath)) {
                Files.write(filePath, Arrays.asList("id,name,email,phone,joined_on,active"));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public synchronized Member save(Member member) throws Exception {
        List<Member> list = findAll();
        if (member.getId() <= 0) {
            int maxId = list.stream().mapToInt(Member::getId).max().orElse(0);
            member.setId(maxId + 1);
            member.setJoinedOn(LocalDate.now());
            list.add(member);
        } else {
            boolean updated = false;
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId() == member.getId()) {
                    list.set(i, member);
                    updated = true;
                    break;
                }
            }
            if (!updated) list.add(member);
        }
        writeAll(list);
        return member;
    }

    @Override
    public synchronized Optional<Member> findById(int id) throws Exception {
        return findAll().stream().filter(m -> m.getId() == id).findFirst();
    }

    @Override
    public synchronized Optional<Member> findByEmail(String email) throws Exception {
        return findAll().stream().filter(m -> email != null && email.equals(m.getEmail())).findFirst();
    }

    @Override
    public synchronized List<Member> findAll() throws Exception {
        if (Files.notExists(filePath)) return new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath);
        List<Member> out = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length < 6) continue;
            try {
                int id = Integer.parseInt(p[0]);
                String name = p[1];
                String email = p[2];
                String phone = p[3];
                LocalDate joined = LocalDate.parse(p[4]);
                boolean active = Boolean.parseBoolean(p[5]);
                Member m = new Member(id, name, email, phone);
                m.setJoinedOn(joined);
                m.setActive(active);
                out.add(m);
            } catch (Exception ex) {
                // skip malformed
            }
        }
        return out;
    }

    @Override
    public synchronized boolean delete(int id) throws Exception {
        List<Member> list = findAll();
        boolean removed = list.removeIf(m -> m.getId() == id);
        if (removed) writeAll(list);
        return removed;
    }

    private void writeAll(List<Member> list) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,email,phone,joined_on,active");
        lines.addAll(list.stream().map(m ->
                String.format("%d,%s,%s,%s,%s,%s",
                        m.getId(),
                        nullToEmpty(m.getName()),
                        nullToEmpty(m.getEmail()),
                        nullToEmpty(m.getPhone()),
                        m.getJoinedOn(),
                        Boolean.toString(m.isActive())
                )
        ).collect(Collectors.toList()));
        Files.write(filePath, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s.replace(",", " ");
    }
}
