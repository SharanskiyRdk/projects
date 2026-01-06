package ru.itis.service.impl;

import ru.itis.service.PasswordEncoder;
import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

public class Argon2PasswordEncoder implements PasswordEncoder {
    private final Argon2 argon2;

    public Argon2PasswordEncoder() {
        this.argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);
    }

    @Override
    public String encode(String rawPassword) {
        try {
            return argon2.hash(10, 65536, 1, rawPassword.toCharArray());
        } finally {
            argon2.wipeArray(rawPassword.toCharArray());
        }
    }

    @Override
    public boolean matches(String rawPassword, String hashPassword) {
        try {
            return argon2.verify(hashPassword, rawPassword.toCharArray());
        } finally {
            argon2.wipeArray(rawPassword.toCharArray());
        }
    }
}