package com.devtalles.rental.shared.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

	private static final String REALM_ACCESS_CLAIM = "realm_access";
	private static final String ROLES_CLAIM = "roles";
	private static final String ROLE_PREFIX = "ROLE_";

	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		return new JwtAuthenticationToken(jwt, extractAuthorities(jwt));
	}

	private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
		Map<String, Object> realmAccess = jwt.getClaim(REALM_ACCESS_CLAIM);
		if (realmAccess == null || !(realmAccess.get(ROLES_CLAIM) instanceof Collection<?> roles)) {
			return List.of();
		}

		return roles.stream()
			.filter(String.class::isInstance)
			.map(String.class::cast)
			.map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role))
			.map(GrantedAuthority.class::cast)
			.toList();
	}
}
