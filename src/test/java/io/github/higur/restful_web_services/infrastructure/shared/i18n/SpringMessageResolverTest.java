package io.github.higur.restful_web_services.infrastructure.shared.i18n;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SpringMessageResolverTest {

    private static final String KEY = "user.not.found";
    private static final String RESOLVED_MESSAGE = "User not found with id: 1";

    @Mock
    private MessageSource messageSource;

    private SpringMessageResolver messageResolver;

    @BeforeEach
    void setUp() {
        messageResolver = new SpringMessageResolver(messageSource);
    }

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void givenKeyAndArgs_whenResolve_thenDelegatesToMessageSourceWithCurrentLocale() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        when(messageSource.getMessage(eq(KEY), eq(new Object[]{1L}), eq(Locale.ENGLISH)))
                .thenReturn(RESOLVED_MESSAGE);

        var result = messageResolver.resolve(KEY, 1l);

        assertThat(result).isEqualTo(RESOLVED_MESSAGE);
    }

    @Test
    void givenDifferentLocaleSet_whenResolve_thenUsesThatLocaleInsteadOfDefault() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("pt-BR"));
        when(messageSource.getMessage(eq(KEY), eq(new Object[]{1L}), eq(Locale.forLanguageTag("pt-BR"))))
                .thenReturn("mocked-message-for-pt-br-locale");

        var result = messageResolver.resolve(KEY, 1L);

        assertThat(result).isEqualTo("mocked-message-for-pt-br-locale");
    }

    @Test
    void givenNoArgs_whenResolve_thenPassesEmptyArgsArray() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        when(messageSource.getMessage(eq("user.name.required"), eq(new Object[]{}), eq(Locale.ENGLISH)))
                .thenReturn("Name is required");

        var result = messageResolver.resolve("user.name.required");

        assertThat(result).isEqualTo("Name is required");
    }

    @Test
    void whenGetCurrentLocale_thenReturnsLocaleFromLocaleContextHolder() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("pt-BR"));

        var result = messageResolver.getCurrentLocale();

        assertThat(result).isEqualTo(Locale.forLanguageTag("pt-BR"));
    }
}
