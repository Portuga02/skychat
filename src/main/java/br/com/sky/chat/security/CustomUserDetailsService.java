package br.com.sky.chat.security;

import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));

        // Usamos o email como "username" do Spring Security e a senha (já criptografada) do banco.
        // Não temos roles/authorities por enquanto - todo usuário logado tem o mesmo nível de acesso.
        return new User(usuario.getEmail(), usuario.getSenha(), java.util.List.of());
    }
}
