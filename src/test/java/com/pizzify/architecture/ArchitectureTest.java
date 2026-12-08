package com.pizzify.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Barreiras de arquitetura (ArchUnit) do backend. Protegem, de forma automatizada:
 *
 * <ol>
 *   <li><b>Clean Architecture</b> dentro de cada módulo: o sentido das dependências entre
 *       {@code domain} → {@code application} → {@code infrastructure}/{@code presentation}.</li>
 *   <li><b>Isolamento dos bounded contexts</b> ({@code customer}, {@code product}, {@code order},
 *       {@code kitchen}, {@code promotion}, {@code reporting}, {@code delivery}, {@code payment},
 *       {@code inventory}, {@code notification}):
 *       um contexto só alcança outro pela sua <b>porta pública</b> (o {@code Facade} em
 *       {@code application}), e <b>somente</b> a partir da sua própria camada anticorrupção
 *       ({@code infrastructure.acl}). O núcleo ({@code domain}/{@code application}) de cada contexto
 *       nunca conhece outro contexto.</li>
 * </ol>
 *
 * <p>Convenção do projeto: a porta única de cada contexto é o {@code <Contexto>Facade} em
 * {@code application.facade} (ver {@code CustomerFacade}/{@code ProductFacade}). Por isso a ACL do
 * {@code order} depende de {@code customer.application}/{@code product.application} — e só ela.
 */
@AnalyzeClasses(packages = "com.pizzify", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    // ---------------------------------------------------------------------------------------------
    // Camadas (Clean Architecture) — válidas para todos os contextos e para o shared
    // ---------------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule dominio_e_livre_de_framework =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "org.springframework..", "jakarta.persistence..", "lombok..")
            .because("o domínio é POJO puro: sem Spring, JPA ou Lombok");

    @ArchTest
    static final ArchRule dominio_nao_depende_de_camadas_externas =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..application..", "..infrastructure..", "..presentation..")
            .because("o domínio é a camada mais interna e não conhece as de fora");

    @ArchTest
    static final ArchRule application_nao_depende_de_infra_nem_presentation =
        noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..presentation..")
            .because("a aplicação depende só do domínio (portas), nunca dos adaptadores");

    @ArchTest
    static final ArchRule presentation_nao_depende_de_infra =
        noClasses().that().resideInAPackage("..presentation..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
            .because("a apresentação fala com a aplicação (Facade), nunca direto com a infraestrutura");

    // A infraestrutura de um contexto não conhece a application DO PRÓPRIO contexto: os adaptadores
    // implementam portas do domínio. (Falar com OUTRO contexto, pela ACL, é tratado mais abaixo.)
    @ArchTest
    static final ArchRule infra_do_customer_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..customer.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..customer.application..")
            .because("a infraestrutura do customer implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_product_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..product.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..product.application..")
            .because("a infraestrutura do product implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_order_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..order.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..order.application..")
            .because("a infraestrutura do order implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_kitchen_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..kitchen.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..kitchen.application..")
            .because("a infraestrutura do kitchen implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_promotion_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..promotion.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..promotion.application..")
            .because("a infraestrutura do promotion implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_delivery_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..delivery.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..delivery.application..")
            .because("a infraestrutura do delivery implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_payment_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..payment.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..payment.application..")
            .because("a infraestrutura do payment implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_inventory_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..inventory.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..inventory.application..")
            .because("a infraestrutura do inventory implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule infra_do_notification_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..notification.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..notification.application..")
            .because("a infraestrutura do notification implementa portas do seu domínio, não da sua aplicação");

    // ---------------------------------------------------------------------------------------------
    // Isolamento dos bounded contexts
    // ---------------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule customer_nao_conhece_outros_contextos =
        noClasses().that().resideInAPackage("..customer..")
            .should().dependOnClassesThat().resideInAnyPackage("..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .because("o contexto customer é independente de product, order, kitchen, promotion, reporting, delivery, payment, inventory e notification (é o notification que lê o customer pela sua ACL, nunca o contrário)");

    @ArchTest
    static final ArchRule product_nao_conhece_outros_contextos =
        noClasses().that().resideInAPackage("..product..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .because("o contexto product é independente de customer, order, kitchen, promotion, reporting, delivery, payment, inventory e notification (o inventory é que lê o product pela sua ACL, nunca o contrário)");

    // O núcleo do order (domínio + aplicação + apresentação) não conhece outros contextos:
    // a integração é confinada à ACL (infrastructure.acl). O order não conhece o kitchen (é o kitchen
    // que lê/aciona o order pela ACL, nunca o contrário).
    @ArchTest
    static final ArchRule nucleo_do_order_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..order.domain..", "..order.application..", "..order.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .because("domain/application/presentation do order ficam livres de customer/product/kitchen/promotion/reporting/delivery/payment/inventory/notification (INTEG-001); são o reporting, o delivery, o payment, o inventory e o notification que leem/acionam o order pela sua ACL, nunca o contrário");

    @ArchTest
    static final ArchRule so_a_acl_do_order_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..order.infrastructure..")
            .and().resideOutsideOfPackage("..order.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_order_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..order.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer.domain..", "..customer.infrastructure..", "..customer.presentation..",
                "..product.domain..", "..product.infrastructure..", "..product.presentation..")
            .because("a ACL conversa só com a porta pública (Facade/DTOs em application) dos outros contextos, nunca com seus internos");

    // O núcleo do kitchen (domínio + aplicação + apresentação) não conhece outros contextos: a leitura
    // do pedido e o sinal de avanço são confinados à ACL (infrastructure.acl → order.application).
    @ArchTest
    static final ArchRule nucleo_do_kitchen_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..kitchen.domain..", "..kitchen.application..", "..kitchen.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .because("domain/application/presentation do kitchen ficam livres de customer/product/order/promotion/reporting/delivery/payment/inventory/notification (KIT-INTEG-001); são o reporting e o delivery que leem o kitchen/order pela sua ACL, nunca o contrário");

    @ArchTest
    static final ArchRule so_a_acl_do_kitchen_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..kitchen.infrastructure..")
            .and().resideOutsideOfPackage("..kitchen.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_kitchen_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..kitchen.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer..",
                "..product..",
                "..order.domain..", "..order.infrastructure..", "..order.presentation..")
            .because("a ACL do kitchen conversa só com as portas públicas (OrderProgressionFacade/OrderLookupFacade/DTOs em order.application), nunca com os internos do order nem com customer/product");

    // O núcleo do promotion (domínio + aplicação + apresentação) não conhece outros contextos: a
    // leitura do pedido (total/status) é confinada à ACL (infrastructure.acl → order.application). O
    // promotion só lê o pedido; nunca o muta (FR-016), logo não há porta de saída (diferente do kitchen).
    @ArchTest
    static final ArchRule nucleo_do_promotion_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..promotion.domain..", "..promotion.application..", "..promotion.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..reporting..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .because("domain/application/presentation do promotion ficam livres de customer/product/order/kitchen/reporting/delivery/payment/inventory/notification (PROMO-INTEG-001); são o reporting e o payment que leem o promotion pela sua ACL, nunca o contrário");

    @ArchTest
    static final ArchRule so_a_acl_do_promotion_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..promotion.infrastructure..")
            .and().resideOutsideOfPackage("..promotion.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_promotion_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..promotion.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer..",
                "..product..",
                "..kitchen..",
                "..order.domain..", "..order.infrastructure..", "..order.presentation..")
            .allowEmptyShould(true)
            .because("a ACL do promotion conversa só com a porta pública (OrderLookupFacade/DTOs em order.application), nunca com os internos do order nem com customer/product/kitchen");

    // O núcleo do reporting (domínio + aplicação + apresentação) não conhece outros contextos: toda a
    // leitura das fontes (vendas do order, cupons do promotion, produção do kitchen) é confinada à ACL
    // (infrastructure.acl → <fonte>.application). O reporting é somente-leitura; nunca muta as fontes.
    @ArchTest
    static final ArchRule nucleo_do_reporting_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..reporting.domain..", "..reporting.application..", "..reporting.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .because("domain/application/presentation do reporting ficam livres de customer/product/order/kitchen/promotion/delivery/payment/inventory/notification (REPORT-INTEG-001)");

    @ArchTest
    static final ArchRule so_a_acl_do_reporting_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..reporting.infrastructure..")
            .and().resideOutsideOfPackage("..reporting.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_reporting_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..reporting.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer..",
                "..product..",
                "..order.domain..", "..order.infrastructure..", "..order.presentation..",
                "..kitchen.domain..", "..kitchen.infrastructure..", "..kitchen.presentation..",
                "..promotion.domain..", "..promotion.infrastructure..", "..promotion.presentation..")
            .allowEmptyShould(true)
            .because("a ACL do reporting conversa só com as portas públicas (OrderReportingFacade/PromotionReportingFacade/KitchenReportingFacade e DTOs em <fonte>.application), nunca com os internos das fontes nem com customer/product");

    // O núcleo do delivery (domínio + aplicação + apresentação) não conhece outros contextos: a leitura
    // do pedido (snapshot/estado) e o sinal de avanço após a entrega são confinados à ACL
    // (infrastructure.acl → order.application). Espelha o elo cozinha↔order (DEL-INTEG-001).
    @ArchTest
    static final ArchRule nucleo_do_delivery_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..delivery.domain..", "..delivery.application..", "..delivery.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..payment..", "..inventory..", "..notification..")
            .because("domain/application/presentation do delivery ficam livres de customer/product/order/kitchen/promotion/reporting/payment/inventory/notification (DEL-INTEG-001); a integração com o order fica confinada à ACL");

    @ArchTest
    static final ArchRule so_a_acl_do_delivery_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..delivery.infrastructure..")
            .and().resideOutsideOfPackage("..delivery.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_delivery_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..delivery.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer..",
                "..product..",
                "..kitchen..",
                "..promotion..",
                "..reporting..",
                "..order.domain..", "..order.infrastructure..", "..order.presentation..")
            .allowEmptyShould(true)
            .because("a ACL do delivery conversa só com as portas públicas (OrderLookupFacade/OrderProgressionFacade/DTOs em order.application), nunca com os internos do order nem com os demais contextos");

    // O núcleo do payment (domínio + aplicação + apresentação) não conhece outros contextos: a leitura
    // do pedido (total/estado) e do desconto do cupom é confinada à ACL (infrastructure.acl →
    // order.application / promotion.application). O payment é ortogonal: só lê o order/promotion, nunca
    // os muta — sem porta de saída (PAY-INTEG-001/PAY-ORTH-001).
    @ArchTest
    static final ArchRule nucleo_do_payment_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..payment.domain..", "..payment.application..", "..payment.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..inventory..", "..notification..")
            .because("domain/application/presentation do payment ficam livres de customer/product/order/kitchen/promotion/reporting/delivery/inventory/notification (PAY-INTEG-001); a leitura do order e do promotion fica confinada à ACL");

    @ArchTest
    static final ArchRule so_a_acl_do_payment_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..payment.infrastructure..")
            .and().resideOutsideOfPackage("..payment.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_payment_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..payment.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer..",
                "..product..",
                "..kitchen..",
                "..reporting..",
                "..delivery..",
                "..order.domain..", "..order.infrastructure..", "..order.presentation..",
                "..promotion.domain..", "..promotion.infrastructure..", "..promotion.presentation..")
            .allowEmptyShould(true)
            .because("a ACL do payment conversa só com as portas públicas (OrderLookupFacade/PromotionLookupFacade e DTOs em order.application/promotion.application), nunca com os internos do order/promotion nem com os demais contextos");

    // O núcleo do inventory (domínio + aplicação + apresentação) não conhece outros contextos: a leitura
    // do produto do catálogo (004, ao definir a ficha técnica) e dos itens do pedido (005, na baixa por
    // consumo) é confinada à ACL (infrastructure.acl → product.application / order.application). O
    // inventory é consumidor-folha: só lê product/order, nunca os muta — sem porta de saída
    // (INV-INTEG-001/INV-ORTH-001).
    @ArchTest
    static final ArchRule nucleo_do_inventory_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..inventory.domain..", "..inventory.application..", "..inventory.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..notification..")
            .because("domain/application/presentation do inventory ficam livres de customer/product/order/kitchen/promotion/reporting/delivery/payment/notification (INV-INTEG-001); a leitura do product e do order fica confinada à ACL");

    @ArchTest
    static final ArchRule so_a_acl_do_inventory_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..inventory.infrastructure..")
            .and().resideOutsideOfPackage("..inventory.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_inventory_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..inventory.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer..",
                "..kitchen..",
                "..promotion..",
                "..reporting..",
                "..delivery..",
                "..payment..",
                "..product.domain..", "..product.infrastructure..", "..product.presentation..",
                "..order.domain..", "..order.infrastructure..", "..order.presentation..")
            .allowEmptyShould(true)
            .because("a ACL do inventory conversa só com as portas públicas (ProductLookupFacade/OrderLookupFacade e DTOs em product.application/order.application), nunca com os internos do product/order nem com os demais contextos");

    // O núcleo do notification (domínio + aplicação + apresentação) não conhece outros contextos: a
    // leitura do pedido (id/cliente) e do cliente (nome/e-mail/telefone) é confinada à ACL
    // (infrastructure.acl → order.application / customer.application). O notification é consumidor-folha e
    // ortogonal: só lê order/customer, nunca os muta; o envio ao provedor externo fica em
    // infrastructure.integration (não é outro bounded context) — NOT-INTEG-001/NOT-ORTH-001.
    @ArchTest
    static final ArchRule nucleo_do_notification_nao_conhece_outros_contextos =
        noClasses().that().resideInAnyPackage(
                "..notification.domain..", "..notification.application..", "..notification.presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..inventory..")
            .because("domain/application/presentation do notification ficam livres de customer/product/order/kitchen/promotion/reporting/delivery/payment/inventory (NOT-INTEG-001); a leitura do order e do customer fica confinada à ACL");

    @ArchTest
    static final ArchRule so_a_acl_do_notification_alcanca_outros_contextos =
        noClasses().that().resideInAPackage("..notification.infrastructure..")
            .and().resideOutsideOfPackage("..notification.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..inventory..")
            .because("apenas a camada anticorrupção (infrastructure.acl) integra com outros contextos");

    @ArchTest
    static final ArchRule acl_do_notification_so_toca_a_porta_publica_dos_outros =
        noClasses().that().resideInAPackage("..notification.infrastructure.acl..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..product..",
                "..kitchen..",
                "..promotion..",
                "..reporting..",
                "..delivery..",
                "..payment..",
                "..inventory..",
                "..order.domain..", "..order.infrastructure..", "..order.presentation..",
                "..customer.domain..", "..customer.infrastructure..", "..customer.presentation..")
            .allowEmptyShould(true)
            .because("a ACL do notification conversa só com as portas públicas (OrderLookupFacade/CustomerLookupFacade e DTOs em order.application/customer.application), nunca com os internos do order/customer nem com os demais contextos");

    @ArchTest
    static final ArchRule integracao_de_saida_do_notification_nao_conhece_outros_contextos =
        noClasses().that().resideInAPackage("..notification.infrastructure.integration..")
            .should().dependOnClassesThat().resideInAnyPackage("..customer..", "..product..", "..order..", "..kitchen..", "..promotion..", "..reporting..", "..delivery..", "..payment..", "..inventory..")
            .allowEmptyShould(true)
            .because("o envio ao provedor externo (infrastructure.integration) fala com o provedor, nunca com outro bounded context (NOT-SEND-001)");

    // O identity (013) é um bounded context independente e uma camada de segurança transversal: não tem
    // ACL, não lê nem muta nenhum contexto de negócio. A autorização é feita por rota/método (strings em
    // SecurityConfig), nunca por dependência de código — por isso os contextos 001–012 ficam intocados.
    @ArchTest
    static final ArchRule infra_do_identity_nao_depende_da_sua_application =
        noClasses().that().resideInAPackage("..identity.infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..identity.application..")
            .because("a infraestrutura do identity (segurança, persistência, token, bootstrap) implementa portas do seu domínio, não da sua aplicação");

    @ArchTest
    static final ArchRule identity_nao_conhece_contextos_de_negocio =
        noClasses().that().resideInAPackage("..identity..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "..customer..", "..product..", "..order..", "..kitchen..", "..promotion..",
                "..reporting..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .because("o identity é independente e não tem ACL: não lê nem altera nenhum contexto de negócio; a autorização é por rota (strings), não por import (AUTH-INTEG-002)");

    @ArchTest
    static final ArchRule nenhum_contexto_de_negocio_conhece_o_identity =
        noClasses().that().resideInAnyPackage(
                "..customer..", "..product..", "..order..", "..kitchen..", "..promotion..",
                "..reporting..", "..delivery..", "..payment..", "..inventory..", "..notification..")
            .should().dependOnClassesThat().resideInAPackage("..identity..")
            .because("a identidade/autorização é transversal; nenhum contexto de negócio (001–012) depende do identity — eles permanecem intocados (AUTH-INTEG-001)");

    // ---------------------------------------------------------------------------------------------
    // Sem ciclos entre os contextos
    // ---------------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule contextos_sem_ciclos =
        slices().matching("com.pizzify.(*)..").should().beFreeOfCycles()
            .because("as dependências entre contextos são acíclicas (order → customer/product → shared)");
}
