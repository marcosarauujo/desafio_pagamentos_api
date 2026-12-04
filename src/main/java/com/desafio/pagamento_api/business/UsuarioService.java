package com.desafio.pagamento_api.business;


import com.desafio.pagamento_api.business.dto.in.LoginRequestDTO;
import com.desafio.pagamento_api.business.dto.in.UsuarioRequestDTO;
import com.desafio.pagamento_api.business.dto.out.UsuarioResponseDTO;
import com.desafio.pagamento_api.business.mapper.UsuarioMapper;
import com.desafio.pagamento_api.infrastructure.exceptions.NegocioException;
import com.desafio.pagamento_api.infrastructure.exceptions.UnauthorizedException;
import com.desafio.pagamento_api.infrastructure.repository.UsuarioRepository;
import com.desafio.pagamento_api.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public UsuarioResponseDTO salvaUsuario(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new NegocioException("E-mail já cadastrado: " + dto.getEmail());
        }
        dto.setSenha(passwordEncoder.encode(dto.getSenha()));
        return usuarioMapper.toResponseDTO(
                usuarioRepository.save(usuarioMapper.toEntity(dto)
                )
        );
    }
    public String login(LoginRequestDTO dto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getSenha())
            );
            return "Bearer " + jwtUtil.generateToken(authentication.getName());
        } catch (BadCredentialsException | UsernameNotFoundException e) {
            throw new UnauthorizedException("Usuário ou senha inválidos.");
        }
    }
}
