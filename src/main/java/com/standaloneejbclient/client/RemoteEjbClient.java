package com.standaloneejbclient.client;

import com.calculatorlocalejb.CalculatorRemote;
import com.shoppingejb.ShoppingCartService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Properties;

@Component
public class RemoteEjbClient {

    private static final String CALCULATOR_JNDI =
            "java:jboss/exported/CalculatorRemoteEJB/CalculatorRemoteBean!com.calculatorlocalejb.CalculatorRemote";

    private static final String SHOPPING_JNDI =
            "java:jboss/exported/ShoppingEJB/ShoppingCartServiceBean!com.shoppingejb.ShoppingCartService";

    private volatile CalculatorRemote calculatorRemote;
    private volatile ShoppingCartService shoppingCartService;
    private final String providerUrl;
    private final String securityPrincipal;
    private final String securityCredentials;

    public RemoteEjbClient(
            @Value("${ejb.provider.url:http-remoting://localhost:8080}") String providerUrl,
            @Value("${ejb.security.principal:}") String securityPrincipal,
            @Value("${ejb.security.credentials:}") String securityCredentials
    ) {
        this.providerUrl = providerUrl;
        this.securityPrincipal = securityPrincipal;
        this.securityCredentials = securityCredentials;
    }

    public int add(int a, int b) {
        ensureInitialized();
        return calculatorRemote.add(a, b);
    }

    public synchronized String addToCartAndView(String item) {
        ensureInitialized();
        shoppingCartService.addItem(item);
        return shoppingCartService.viewCart();
    }

    private Context createContext() throws NamingException {
        Properties properties = new Properties();
        properties.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory");
        properties.put(Context.PROVIDER_URL, providerUrl);
        if (!securityPrincipal.isBlank()) {
            properties.put(Context.SECURITY_PRINCIPAL, securityPrincipal);
        }
        if (!securityCredentials.isBlank()) {
            properties.put(Context.SECURITY_CREDENTIALS, securityCredentials);
        }
        return new InitialContext(properties);
    }

    private void ensureInitialized() {
        if (calculatorRemote != null && shoppingCartService != null) {
            return;
        }
        synchronized (this) {
            if (calculatorRemote != null && shoppingCartService != null) {
                return;
            }
            try {
                Context context = createContext();
                this.calculatorRemote = CalculatorRemote.class.cast(context.lookup(CALCULATOR_JNDI));
                this.shoppingCartService = ShoppingCartService.class.cast(context.lookup(SHOPPING_JNDI));
            } catch (NamingException e) {
                throw new IllegalStateException("Failed to initialize remote EJB references", e);
            }
        }
    }
}
