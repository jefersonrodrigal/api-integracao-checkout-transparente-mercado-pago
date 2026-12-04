package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import java.util.Map;

/**
 * Descrições dos códigos de erro do POST /oauth/token, conforme a referência:
 * https://www.mercadopago.com.br/developers/pt/reference/authentication/oauth/_oauth_token/post
 * Usadas quando o Mercado Pago devolve só o código, sem "message".
 */
final class OAuthErrorDescriptions {

    private static final Map<String, String> DESCRIPTIONS = Map.of(
            "invalid_client", "client_id e/ou client_secret inválidos. Confira o Client ID e o Client Secret nas credenciais de produção da aplicação.",
            "invalid_grant", "authorization_code ou refresh_token inválido, expirado ou revogado, usado no fluxo errado, de outro client, ou redirect_uri diferente do configurado na aplicação.",
            "invalid_scope", "Escopo inválido, desconhecido ou malformado. Valores permitidos: offline_access, write, read.",
            "invalid_request", "Falta um parâmetro obrigatório, há parâmetro ou valor não suportado, valor repetido ou requisição malformada.",
            "unsupported_grant_type", "grant_type não suportado.",
            "forbidden", "A chamada não autoriza o acesso; possivelmente está sendo usado o token de outro usuário.",
            "unauthorized_client", "A aplicação não tem grant com o usuário, ou os escopos dela com esse usuário não permitem criar o token.",
            "local_rate_limited", "Limite de requisições atingido. Tente novamente em instantes.");

    private OAuthErrorDescriptions() {
    }

    static String describe(String errorCode) {
        return errorCode == null ? null : DESCRIPTIONS.get(errorCode);
    }
}
