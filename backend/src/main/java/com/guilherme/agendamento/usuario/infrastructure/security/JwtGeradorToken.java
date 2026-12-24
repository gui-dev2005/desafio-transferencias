package com.guilherme.agendamento.usuario.infrastructure.security;

import com.guilherme.agendamento.usuario.application.port.GeradorToken;
import com.guilherme.agendamento.usuario.domain.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Component
public class JwtGeradorToken implements GeradorToken {

    private final JwtEncoder encoder;
    private final Clock clock;
    private final Duration validade;

    public JwtGeradorToken(JwtEncoder encoder, Clock clock,
                           @Value("${app.jwt.validade}") Duration validade) {
        this.encoder = encoder;
        this.clock = clock;
        this.validade = validade;
    }

    @Override
    public String gerar(Usuario usuario) {
        Instant agora = clock.instant();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .claim("conta", usuario.getConta())
                .build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}