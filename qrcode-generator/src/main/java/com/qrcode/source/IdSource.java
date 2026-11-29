package com.qrcode.source;

import java.util.List;

@FunctionalInterface
public interface IdSource {
    List<String> fetchIds() throws Exception;
}
