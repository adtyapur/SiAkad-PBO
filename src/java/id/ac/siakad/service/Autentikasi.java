package id.ac.siakad.service;

import id.ac.siakad.domain.Sesi;

import java.util.Optional;

public interface Autentikasi {
    Optional<Sesi> login(String email, String sandi);

    void logout(Sesi sesi);
}
