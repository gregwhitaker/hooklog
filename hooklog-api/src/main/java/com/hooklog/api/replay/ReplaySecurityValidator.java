package com.hooklog.api.replay;

import com.hooklog.api.common.error.BadRequestException;
import com.hooklog.api.config.HooklogProperties;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ReplaySecurityValidator {
    private final HooklogProperties properties;

    public ReplaySecurityValidator(HooklogProperties properties) {
        this.properties = properties;
    }

    public URI validate(String rawUrl) {
        URI uri;
        try {
            uri = URI.create(rawUrl);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Target URL is invalid");
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            throw new BadRequestException("Target URL must use http or https");
        }
        if (uri.getHost() == null || uri.getUserInfo() != null) {
            throw new BadRequestException("Target URL must include a host and no user info");
        }
        if (!properties.allowPrivateReplayTargets()) {
            validatePublicHost(uri.getHost());
        }
        return uri;
    }

    private void validatePublicHost(String host) {
        String lowerHost = host.toLowerCase(Locale.ROOT);
        if (lowerHost.equals("localhost") || lowerHost.endsWith(".localhost")) {
            throw new BadRequestException("Replay target is blocked by SSRF protection");
        }
        try {
            InetAddress[] addresses = InetAddress.getAllByName(host);
            for (InetAddress address : addresses) {
                if (!isPublic(address)) {
                    throw new BadRequestException("Replay target resolves to a private or reserved address");
                }
            }
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Replay target host could not be resolved");
        }
    }

    private boolean isPublic(InetAddress address) {
        if (address.isAnyLocalAddress()
                || address.isLoopbackAddress()
                || address.isLinkLocalAddress()
                || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return false;
        }
        byte[] bytes = address.getAddress();
        if (address instanceof Inet4Address) {
            int first = bytes[0] & 0xff;
            int second = bytes[1] & 0xff;
            return first != 10
                    && first != 127
                    && !(first == 172 && second >= 16 && second <= 31)
                    && !(first == 192 && second == 168)
                    && !(first == 169 && second == 254)
                    && !(first == 100 && second >= 64 && second <= 127)
                    && !(first == 0)
                    && !(first >= 224)
                    && !(first == 198 && (second == 18 || second == 19))
                    && !(first == 192 && second == 0)
                    && !(first == 192 && second == 0 && (bytes[2] & 0xff) == 2)
                    && !(first == 198 && second == 51 && (bytes[2] & 0xff) == 100)
                    && !(first == 203 && second == 0 && (bytes[2] & 0xff) == 113);
        }
        if (address instanceof Inet6Address) {
            return !address.isLoopbackAddress()
                    && !address.isLinkLocalAddress()
                    && !address.isSiteLocalAddress()
                    && !address.getHostAddress().startsWith("fc")
                    && !address.getHostAddress().startsWith("fd")
                    && !address.getHostAddress().startsWith("fe80");
        }
        return false;
    }
}
