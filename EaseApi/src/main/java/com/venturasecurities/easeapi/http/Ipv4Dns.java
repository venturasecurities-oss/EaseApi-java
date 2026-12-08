package com.venturasecurities.easeapi.http;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Dns;

/**
 * Resolves host names to IPv4 addresses only.
 *
 * <p>Used by the SDK's OkHttp clients so connections default to IPv4. Pass
 * {@code enableIpv6} to {@link com.venturasecurities.easeapi.EaseApiGateway} or
 * {@link com.venturasecurities.easeapi.ticker.EaseApiTicker} to let the
 * operating system choose the address family instead (dual stack).</p>
 */
public final class Ipv4Dns implements Dns {

    private final Dns delegate;

    public Ipv4Dns() {
        this(Dns.SYSTEM);
    }

    public Ipv4Dns(Dns delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<InetAddress> lookup(String hostname) throws UnknownHostException {
        // Never rewrite IP literals; a host name cannot contain a colon.
        if (hostname != null && hostname.indexOf(':') >= 0) {
            return delegate.lookup(hostname);
        }

        List<InetAddress> addresses = delegate.lookup(hostname);
        List<InetAddress> ipv4 = new ArrayList<>(addresses.size());
        for (InetAddress address : addresses) {
            if (address instanceof Inet4Address) {
                ipv4.add(address);
            }
        }

        if (ipv4.isEmpty()) {
            throw new UnknownHostException("No IPv4 address for " + hostname);
        }
        return ipv4;
    }
}
