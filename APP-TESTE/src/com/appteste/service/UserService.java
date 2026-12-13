package com.appteste.service;

import com.appteste.model.User;
import java.util.ArrayList;
import java.util.List;

public class UserService {
    private List<User> usuarios = new ArrayList<>();
    private int nextId = 1;

    public List<User> listarTodos() {
        return usuarios;
    }

    public User buscarPorId(int id) {
        for (User u : usuarios) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    public User criar(User user) {
        user.setId(nextId++);
        usuarios.add(user);
        return user;
    }

    public boolean atualizar(int id, User user) {
        for (int i = 0; i < usuarios.size(); i++) {
            User u = usuarios.get(i);
            if (u.getId() == id) {
                u.setNome(user.getNome());
                u.setEmail(user.getEmail());
                return true;
            }
        }
        return false;
    }

    public boolean deletar(int id) {
        return usuarios.removeIf(u -> u.getId() == id);
    }
}