package cl.reverso.security;

import cl.reverso.entity.Usuario;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

/** Emite tokens JWT firmados con HS256 y con fecha de expiración. */
@Service
public class TokenService {

    public static final String CLAIM_ROL = "rol";

    private final JwtEncoder encoder;
    private final JwtProperties propiedades;

    public TokenService(JwtEncoder encoder, JwtProperties propiedades) {
        this.encoder = encoder;
        this.propiedades = propiedades;
    }

    /** Token emitido junto con su instante de expiración. */
    public record TokenEmitido(String valor, Instant expiraEn) { }

    public TokenEmitido emitir(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(propiedades.expiracion());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("reverso")
                .issuedAt(ahora)
                .expiresAt(expira)
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenEmitido(token, expira);
    }
}
