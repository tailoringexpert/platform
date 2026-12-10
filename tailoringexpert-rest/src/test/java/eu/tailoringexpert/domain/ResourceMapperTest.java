/*-
 * #%L
 * TailoringExpert
 * %%
 * Copyright (C) 2022 Michael Bädorf and others
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/gpl-3.0.html>.
 * #L%
 */
package eu.tailoringexpert.domain;

import static eu.tailoringexpert.domain.Phase.A;
import static eu.tailoringexpert.domain.Phase.C;
import static eu.tailoringexpert.domain.ProjectState.ONGOING;
import static eu.tailoringexpert.domain.TailoringState.AGREED;
import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static java.nio.file.Files.newInputStream;
import static java.nio.file.Paths.get;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.Link;

import eu.tailoringexpert.domain.PathContext.PathContextBuilder;
import lombok.extern.log4j.Log4j2;

@Log4j2
class ResourceMapperTest {

    private ResourceMapper mapper;

    private String host;

    @BeforeEach
    void setup() {
        this.host = "/api";
        this.mapper = new ResourceMapperGenerated();
        this.mapper.setContextPath("/api");
    }

    @Test
    void toResoure_BaseCatalogVersionNull_NullReturnd() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();

        CatalogVersion baseCatalogVersion = null;

        // act
        BaseCatalogVersionResource actual = mapper.toResource(pathContext, baseCatalogVersion);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResoure_BaseCatalogVersionValid_DataAndLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();

        CatalogVersion baseCatalogVersion = new CatalogVersion() {
            @Override
            public String getVersion() {
                return "8.2.1";
            }

            @Override
            public ZonedDateTime getValidFrom() {
                return ZonedDateTime.now();
            }

            @Override
            public ZonedDateTime getValidUntil() {
                return null;
            }
        };

        // act
        BaseCatalogVersionResource actual = mapper.toResource(pathContext, baseCatalogVersion);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getVersion()).isEqualTo("8.2.1");
        assertThat(actual.getValidFrom()).isNotNull();
        assertThat(actual.getValidUntil()).isNull();
        assertThat(actual.getValid()).isTrue();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/catalog/8.2.1", "self"),
                Link.of(this.host + "/catalog/8.2.1/project", "project"),
                Link.of(this.host + "/catalog/8.2.1/pdf", "pdf"),
                Link.of(this.host + "/catalog/8.2.1/excel", "excel"),
                Link.of(this.host + "/catalog/8.2.1/json", "json"),
                Link.of(this.host + "/catalog/8.2.1/document", "document"),
                Link.of(this.host + "/catalog/8.2.1/validuntil/{validuntil}", "validuntil"));

    }

    @Test
    void toResoure_BaseCatalogVersionNotValid_DataAndLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();

        CatalogVersion baseCatalogVersion = new CatalogVersion() {
            @Override
            public String getVersion() {
                return "8.2.1";
            }

            @Override
            public ZonedDateTime getValidFrom() {
                return ZonedDateTime.now();
            }

            @Override
            public ZonedDateTime getValidUntil() {
                return ZonedDateTime.now().minusDays(1);
            }
        };

        // act
        BaseCatalogVersionResource actual = mapper.toResource(pathContext, baseCatalogVersion);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getVersion()).isEqualTo("8.2.1");
        assertThat(actual.getValidFrom()).isNotNull();
        assertThat(actual.getValidUntil()).isNotNull();
        assertThat(actual.getValid()).isFalse();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/catalog/8.2.1", "self"),
                Link.of(this.host + "/catalog/8.2.1/project", "project"),
                Link.of(this.host + "/catalog/8.2.1/pdf", "pdf"),
                Link.of(this.host + "/catalog/8.2.1/excel", "excel"),
                Link.of(this.host + "/catalog/8.2.1/json", "json"),
                Link.of(this.host + "/catalog/8.2.1/document", "document"),
                Link.of(this.host + "/catalog/8.2.1/validuntil/{validuntil}", "validuntil"));

    }

    @Test
    void toResource_ProjectInformationNull_NullReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        ProjectInformation projectInformation = null;

        // act
        ProjectResource actual = mapper.toResource(pathContext, projectInformation);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_ProjectInformation_DataAndLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .catalog("8.2.1");

        ProjectInformation projectInformation = ProjectInformation.builder()
                .identifier("SAMPLE")
                .state(ONGOING)
                .tailorings(asList(
                        TailoringInformation.builder().name("master").state(AGREED).build(),
                        TailoringInformation.builder().name("master1").state(AGREED).build()))
                .build();

        // act
        ProjectResource actual = mapper.toResource(pathContext, projectInformation);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getName()).isEqualTo(projectInformation.getIdentifier());
        assertThat(actual.getTailorings()).hasSize(2);
        assertThat(actual.getTailorings()).extracting("name").containsExactlyInAnyOrder("master", "master1");

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE", "self"),
                Link.of(this.host + "/project/SAMPLE/selectionvector", "selectionvector"),
                Link.of(this.host + "/project/SAMPLE/screeningsheet", "screeningsheet"),
                Link.of(this.host + "/project/SAMPLE/tailoring", "tailoring"),
                Link.of(this.host + "/project/SAMPLE/state/COMPLETED", "state"));
    }

    @Test
    void toResource_ProjectInformationNoTailoringInformation_DataWithNullTailoringsReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .catalog("8.2.1");

        ProjectInformation projectInformation = ProjectInformation.builder()
                .identifier("SAMPLE")
                .state(ONGOING)
                .tailorings(null)
                .build();

        // act
        ProjectResource actual = mapper.toResource(pathContext, projectInformation);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getName()).isEqualTo(projectInformation.getIdentifier());
        assertThat(actual.getTailorings()).isNull();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE", "self"),
                Link.of(this.host + "/project/SAMPLE/selectionvector", "selectionvector"),
                Link.of(this.host + "/project/SAMPLE/screeningsheet", "screeningsheet"),
                Link.of(this.host + "/project/SAMPLE/tailoring", "tailoring"),
                Link.of(this.host + "/project/SAMPLE/state/COMPLETED", "state"));
    }

    @Test
    void toResource_ProjectInformationCreationTimestampAvailable_DataAndLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .catalog("8.2.1");

        ZonedDateTime now = ZonedDateTime.now();
        ProjectInformation projekt = ProjectInformation.builder()
                .identifier("SAMPLE")
                .state(ONGOING)
                .creationTimestamp(now)
                .tailorings(asList(
                        TailoringInformation.builder().name("master").state(AGREED).build(),
                        TailoringInformation.builder().name("master1").state(AGREED).build()))
                .build();

        // act
        ProjectResource actual = mapper.toResource(pathContext, projekt);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getName()).isEqualTo(projekt.getIdentifier());
        assertThat(actual.getCreationTimestamp()).isEqualTo(DateTimeFormatter.ofPattern("dd.MM.yyyy").format(now));
        assertThat(actual.getTailorings()).hasSize(2);
        assertThat(actual.getTailorings()).extracting("name").containsExactlyInAnyOrder("master", "master1");

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE", "self"),
                Link.of(this.host + "/project/SAMPLE/selectionvector", "selectionvector"),
                Link.of(this.host + "/project/SAMPLE/screeningsheet", "screeningsheet"),
                Link.of(this.host + "/project/SAMPLE/tailoring", "tailoring"),
                Link.of(this.host + "/project/SAMPLE/state/COMPLETED", "state"));
    }

    @Test
    void toResource_TailoriingInformationNull_NullReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        TailoringInformation tailoringInformation = null;

        // act
        TailoringResource actual = mapper.toResource(pathContext, tailoringInformation);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_TailoringInformationMatrix_DataAndLinksReturnd() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master");

        TailoringInformation tailoringInformation = TailoringInformation.builder()
                .name("master")
                .catalogVersion("8.2.1")
                .phases(asList(A, C))
                .state(TailoringState.AGREED)
                .matrix("demo_matrix.xlsx")
                .build();

        // act
        TailoringResource actual = mapper.toResource(pathContext, tailoringInformation);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getName()).isEqualTo("master");
        assertThat(actual.getPhases()).containsExactlyInAnyOrderElementsOf(asList(A, C));

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master", "self"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/screeningsheet", "screeningsheet"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/matrix", "matrix"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/signature", "signature"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/document", "document"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/document/catalog", "tailoringcatalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/compare", "compare"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog", "catalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/name", "name"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/requirement/import", "import"),
                Link.of(this.host + "/catalog/8.2.1/pdf", "basecatalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/attachment", "attachment"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/note", "note"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/state/AGREED", "state"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/requirements/applicabilty",
                        "requirementsapplicability"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/compare/{cproject}/{ctailoring}",
                        "tailoringdiff"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/issue/{issue}", "issue"));
    }

    @Test
    void toResource_TailoringInformationNoMatrix_DataAndLinksReturnd() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master");

        TailoringInformation tailoringInformation = TailoringInformation.builder()
                .name("master")
                .catalogVersion("8.2.1")
                .phases(asList(A, C))
                .state(TailoringState.AGREED)
                .build();

        // act
        TailoringResource actual = mapper.toResource(pathContext, tailoringInformation);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getName()).isEqualTo("master");
        assertThat(actual.getPhases()).containsExactlyInAnyOrderElementsOf(asList(A, C));

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master", "self"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/screeningsheet", "screeningsheet"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/selectionvector", "selectionvector"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/signature", "signature"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/document", "document"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/document/catalog", "tailoringcatalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/compare", "compare"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog", "catalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/name", "name"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/requirement/import", "import"),
                Link.of(this.host + "/catalog/8.2.1/pdf", "basecatalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/attachment", "attachment"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/note", "note"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/state/AGREED", "state"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/requirements/applicabilty",
                        "requirementsapplicability"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/compare/{cproject}/{ctailoring}",
                        "tailoringdiff"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/issue/{issue}", "issue"));
    }

    @Test
    void toResource_ScreeningSheet_NoLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        ScreeningSheet screeningSheet = ScreeningSheet.builder()
                .build();

        // act
        ScreeningSheetResource actual = mapper.toResource(pathContext, screeningSheet);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getLinks()).isEmpty();
    }

    @Test
    void toResource_ProjectScreeningSheetNull_NullReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE");
        ScreeningSheet screeningSheet = null;

        // act
        ScreeningSheetResource actual = mapper.toResource(pathContext, screeningSheet);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_ProjectScreeningSheet_DataAndLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE");

        ScreeningSheetParameter parameter = ScreeningSheetParameter.builder()
                .category("Identifier")
                .value("SAMPLE")
                .build();

        ScreeningSheet screeningSheet = ScreeningSheet.builder()
                .selectionVector(SelectionVector.builder().build())
                .parameters(asList(parameter))
                .build();

        // act
        ScreeningSheetResource actual = mapper.toResource(pathContext, screeningSheet);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getData()).isNull();
        assertThat(actual.getSelectionVector()).isNotNull();
        assertThat(actual.getParameters()).isNotNull();
        assertThat(actual.getParameters()).hasSize(1);
        assertThat(actual.getParameters()).containsOnly(ScreeningSheetParameterResource.builder()
                .label(parameter.getCategory())
                .value(parameter.getValue())
                .build());

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/screeningsheet", "self"),
                Link.of(this.host + "/project/SAMPLE/screeningsheet/pdf", "file")

        );
    }

    @Test
    void toResource_ProjectScreeningSheetScreeningSheetParameterNull_ProjectScreeningParameterNullAndLinksReturnd() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE");

        ScreeningSheet screeningSheet = ScreeningSheet.builder()
                .selectionVector(SelectionVector.builder().build())
                .parameters(null)
                .build();

        // act
        ScreeningSheetResource actual = mapper.toResource(pathContext, screeningSheet);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getData()).isNull();
        assertThat(actual.getSelectionVector()).isNotNull();
        assertThat(actual.getParameters()).isEmpty();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/screeningsheet", "self"),
                Link.of(this.host + "/project/SAMPLE/screeningsheet/pdf", "file")

        );
    }

    @Test
    void toResource_ProjectAndTailoringScreeningSheet_DataAndTailoringLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master");

        ScreeningSheetParameter parameter = ScreeningSheetParameter.builder()
                .category("Identifier")
                .value("SAMPLE")
                .build();

        ScreeningSheet screeningSheet = ScreeningSheet.builder()
                .selectionVector(SelectionVector.builder().build())
                .parameters(asList(parameter))
                .build();

        // act
        ScreeningSheetResource actual = mapper.toResource(pathContext, screeningSheet);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getData()).isNull();
        assertThat(actual.getSelectionVector()).isNotNull();
        assertThat(actual.getParameters()).isNotNull();
        assertThat(actual.getParameters()).hasSize(1);
        assertThat(actual.getParameters()).containsOnly(ScreeningSheetParameterResource.builder()
                .label(parameter.getCategory())
                .value(parameter.getValue())
                .build());

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/screeningsheet", "self"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/screeningsheet/pdf", "file")

        );
    }

    @Test
    void toResource_ProjektScreeningSheetPDFDatenVorhanden_ProjektScreeningDatenUndLinksOk() throws IOException {
        // arrange
        byte[] data;
        try (InputStream is = newInputStream(get("src/test/resources/screeningsheet_0d.pdf"))) {
            assertThat(is).isNotNull();
            data = is.readAllBytes();
        }

        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE");

        ScreeningSheetParameter parameter = ScreeningSheetParameter.builder()
                .category("Identifier")
                .value("SAMPLE")
                .build();

        ScreeningSheet screeningSheet = ScreeningSheet.builder()
                .selectionVector(SelectionVector.builder().build())
                .parameters(asList(parameter))
                .data(data)
                .build();

        // act
        ScreeningSheetResource actual = mapper.toResource(pathContext, screeningSheet);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getSelectionVector()).isNotNull();
        assertThat(actual.getParameters()).isNotNull();
        assertThat(actual.getParameters()).hasSize(1);
        assertThat(actual.getParameters()).containsOnly(ScreeningSheetParameterResource.builder()
                .label(parameter.getCategory())
                .value(parameter.getValue())
                .build());
        assertThat(actual.getData()).isEqualTo(data);

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/screeningsheet", "self"),
                Link.of(this.host + "/project/SAMPLE/screeningsheet/pdf", "file")

        );
    }

    @Test
    void toResource_ProjektNull_NullWirdZurueckGegeben() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        Project project = null;

        // act
        ProjectResource actual = mapper.toResource(pathContext, project);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_Projekt_DatenUndLinksOk() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE");

        Project project = Project.builder()
                .identifier("SAMPLE")
                .state(ONGOING)
                .tailorings(asList(
                        Tailoring.builder()
                                .name("master")
                                .catalog(Catalog.<TailoringRequirement>builder()
                                        .toc(Chapter.<TailoringRequirement>builder()
                                                .number("1")
                                                .build())
                                        .build())
                                .build()))
                .build();

        // act
        ProjectResource actual = mapper.toResource(pathContext, project);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getName()).isEqualTo(project.getIdentifier());
        assertThat(actual.getTailorings()).hasSize(1);

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE", "self"),
                Link.of(this.host + "/project/SAMPLE/selectionvector", "selectionvector"),
                Link.of(this.host + "/project/SAMPLE/screeningsheet", "screeningsheet"),
                Link.of(this.host + "/project/SAMPLE/tailoring", "tailoring"),
                Link.of(this.host + "/project/SAMPLE/state/{state}", "state"));
    }

    @Test
    void toResource_ProjektPhaseNull_NullWirdZurueckGegeben() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        Tailoring tailoring = null;

        // act
        TailoringResource actual = mapper.toResource(pathContext, tailoring);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_Tailoring_DatenUndLinksOk() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master");

        Tailoring tailoring = Tailoring.builder()
                .name("master")
                .state(AGREED)
                .phases(asList(A, C))
                .catalog(Catalog.<TailoringRequirement>builder()
                        .version("8.2.1")
                        .toc(Chapter.<TailoringRequirement>builder().build())
                        .build())
                .build();

        // act
        TailoringResource actual = mapper.toResource(pathContext, tailoring);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getName()).isEqualTo("master");
        assertThat(actual.getPhases()).containsExactlyInAnyOrderElementsOf(asList(A, C));
        assertThat(actual.getCatalogVersion()).isNotNull();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master", "self"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/screeningsheet", "screeningsheet"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/selectionvector", "selectionvector"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/signature", "signature"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/document", "document"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog", "catalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/name", "name"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/attachment", "attachment"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/document/catalog", "tailoringcatalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/compare", "compare"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/requirement/import", "import"),
                Link.of(this.host + "/catalog/8.2.1/pdf", "basecatalog"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/note", "note"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/state/{state}", "state"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/requirements/applicabilty",
                        "requirementsapplicability"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/compare/{cproject}/{ctailoring}",
                        "tailoringdiff"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/issue/{issue}", "issue"));
    }

    @Test
    void toResource_TailoringRequirementNull_NullWirdZurueckGegeben() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        TailoringRequirement anforderung = null;

        // act
        TailoringRequirementResource actual = mapper.toResource(pathContext, anforderung);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_TailoringRequirementSelected_DatenUndLinksOk() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master")
                .chapter("1.4");

        TailoringRequirement anforderung = TailoringRequirement.builder()
                .position("c")
                .text("Dies ist eine Testanforderung")
                .selected(TRUE)
                .reference(Reference.builder().text("Eine Reference").build())
                .build();

        // act
        TailoringRequirementResource actual = mapper.toResource(pathContext, anforderung);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getPosition()).isEqualTo(anforderung.getPosition());
        assertThat(actual.getText()).isEqualTo(anforderung.getText());
        assertThat(actual.getSelected()).isTrue();
        assertThat(actual.getChanged()).isFalse();
        assertThat(actual.getReference()).isEqualTo("Eine Reference");

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c", "self"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c/selected/false", "selected"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c/text", "text"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c/changes", "requirementchanges"));
    }

    @Test
    void toResource_TailoringRequirementNoSelected_DatenUndLinksOk() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master")
                .chapter("1.4");

        TailoringRequirement requirement = TailoringRequirement.builder()
                .position("c")
                .text("Dies ist eine Testanforderung")
                .selected(FALSE)
                .reference(Reference.builder().text("Eine Reference").build())
                .build();

        // act
        TailoringRequirementResource actual = mapper.toResource(pathContext, requirement);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getPosition()).isEqualTo(requirement.getPosition());
        assertThat(actual.getText()).isEqualTo(requirement.getText());
        assertThat(actual.getSelected()).isFalse();
        assertThat(actual.getChanged()).isFalse();
        assertThat(actual.getReference()).isEqualTo("Eine Reference");

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c", "self"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c/selected/true", "selected"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c/text", "text"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.4/c/changes", "requirementchanges"));
    }

    @Test
    void toResource_DocumentSignatureNull_NullReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        DocumentSignature documentSignature = null;

        // act
        DocumentSignatureResource actual = mapper.toResource(pathContext, documentSignature);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_DocumentSignature_DataAndLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master");

        DocumentSignature documentSignature = DocumentSignature.builder()
                .faculty("Software")
                .signee("Hans Dampf")
                .state(DocumentSignatureState.AGREED)
                .applicable(TRUE)
                .build();

        // act
        DocumentSignatureResource actual = mapper.toResource(pathContext, documentSignature);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getFaculty()).isEqualTo(documentSignature.getFaculty());
        assertThat(actual.getSignee()).isEqualTo(documentSignature.getSignee());
        assertThat(actual.getState()).isEqualTo(documentSignature.getState());
        assertThat(actual.getApplicable()).isEqualTo(documentSignature.getApplicable());

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/signature/Software", "self"));
    }

    @Test
    void toResource_ChapterNull_NulReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        Chapter<TailoringRequirement> chapter = null;

        // act
        TailoringCatalogChapterResource actual = mapper.toResource(pathContext, chapter);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_Chapter_DataAndLinksReturned() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master")
                .chapter("1.1");

        Chapter<TailoringRequirement> chapter = Chapter.<TailoringRequirement>builder()
                .number("1.1")
                .chapters(List.of(
                        Chapter.<TailoringRequirement>builder().name("1.2").build()))
                .build();

        // act
        TailoringCatalogChapterResource actual = mapper.toResource(pathContext, chapter);

        // assert
        assertThat(actual).isNotNull();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.1", "self"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.1/requirement", "requirement"),
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog/1.1/selected/{selected}", "selection"));
    }

    @Test
    void toResource_SelectionVectorNull_NullWirdZurueckGegeben() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        SelectionVector selectionVector = null;

        // act
        SelectionVectorResource actual = mapper.toResource(pathContext, selectionVector);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_ProjectSelectionVector_DatenUndLinksOK() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE");

        SelectionVector selectionVector = SelectionVector.builder()
                .level("G", 1)
                .level("E", 2)
                .level("M", 3)
                .level("P", 4)
                .level("A", 5)
                .level("Q", 6)
                .level("S", 7)
                .level("W", 8)
                .level("O", 9)
                .level("R", 10)
                .build();

        // act
        SelectionVectorResource actual = mapper.toResource(pathContext, selectionVector);

        // assert
        assertThat(actual.getLevels()).containsEntry("G", 1);
        assertThat(actual.getLevels()).containsEntry("E", 2);
        assertThat(actual.getLevels()).containsEntry("M", 3);
        assertThat(actual.getLevels()).containsEntry("P", 4);
        assertThat(actual.getLevels()).containsEntry("A", 5);
        assertThat(actual.getLevels()).containsEntry("Q", 6);
        assertThat(actual.getLevels()).containsEntry("S", 7);
        assertThat(actual.getLevels()).containsEntry("W", 8);
        assertThat(actual.getLevels()).containsEntry("O", 9);
        assertThat(actual.getLevels()).containsEntry("R", 10);

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/selectionvector", "self"));
    }

    @Test
    void toResource_TailoringSelectionVector_DatenUndLinksOK() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master");

        SelectionVector selectionVector = SelectionVector.builder()
                .level("G", 1)
                .level("E", 2)
                .level("M", 3)
                .level("P", 4)
                .level("A", 5)
                .level("Q", 6)
                .level("S", 7)
                .level("W", 8)
                .level("O", 9)
                .level("R", 10)
                .build();

        // act
        SelectionVectorResource actual = mapper.toResource(pathContext, selectionVector);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getLevels()).containsEntry("G", 1);
        assertThat(actual.getLevels()).containsEntry("E", 2);
        assertThat(actual.getLevels()).containsEntry("M", 3);
        assertThat(actual.getLevels()).containsEntry("P", 4);
        assertThat(actual.getLevels()).containsEntry("A", 5);
        assertThat(actual.getLevels()).containsEntry("Q", 6);
        assertThat(actual.getLevels()).containsEntry("S", 7);
        assertThat(actual.getLevels()).containsEntry("W", 8);
        assertThat(actual.getLevels()).containsEntry("O", 9);
        assertThat(actual.getLevels()).containsEntry("R", 10);

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/selectionvector", "self"));
    }

    @Test
    void toResource_EmptyPathConext_NoLinks() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();

        SelectionVector selectionVector = SelectionVector.builder()
                .level("G", 1)
                .level("E", 2)
                .level("M", 3)
                .level("P", 4)
                .level("A", 5)
                .level("Q", 6)
                .level("S", 7)
                .level("W", 8)
                .level("O", 9)
                .level("R", 10)
                .build();

        // act
        SelectionVectorResource actual = mapper.toResource(pathContext, selectionVector);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getLevels()).containsEntry("G", 1);
        assertThat(actual.getLevels()).containsEntry("E", 2);
        assertThat(actual.getLevels()).containsEntry("M", 3);
        assertThat(actual.getLevels()).containsEntry("P", 4);
        assertThat(actual.getLevels()).containsEntry("A", 5);
        assertThat(actual.getLevels()).containsEntry("Q", 6);
        assertThat(actual.getLevels()).containsEntry("S", 7);
        assertThat(actual.getLevels()).containsEntry("W", 8);
        assertThat(actual.getLevels()).containsEntry("O", 9);
        assertThat(actual.getLevels()).containsEntry("R", 10);

        assertThat(actual.getLinks()).isEmpty();
    }

    @Test
    void toResource_KatalogNull_NullWirdZurueckGegeben() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();
        Catalog<TailoringRequirement> domain = null;

        // act
        TailoringCatalogResource actual = mapper.toResource(pathContext, domain);

        // assert
        assertThat(actual).isNull();
    }

    @Test
    void toResource_TailoringCatalog_DatenUndLinksOK() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master");

        Catalog<TailoringRequirement> domain = Catalog.<TailoringRequirement>builder()
                .toc(Chapter.<TailoringRequirement>builder().build())
                .build();

        // act
        TailoringCatalogResource actual = mapper.toResource(pathContext, domain);

        // assert
        assertThat(actual).isNotNull();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/catalog", "self"));
    }

    @Test
    void toResource_Note_DatenUndLinksOK() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master")
                .note("1");

        Note domain = Note.builder()
                .number(1)
                .text("Demotext")
                .creationTimestamp(ZonedDateTime.now())
                .build();

        // act
        NoteResource actual = mapper.toResource(pathContext, domain);

        // assert
        assertThat(actual).isNotNull();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/note/1", "self"));
    }

    @Test
    void toResource_File_DatenUndLinksOK() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master")
                .note("1");

        File domain = File.builder()
                .name("demo.pdf")
                .data("demo.pdf".getBytes(StandardCharsets.UTF_8))
                .build();

        // act
        FileResource actual = mapper.toResource(pathContext, domain);

        // assert
        assertThat(actual).isNotNull();

        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/project/SAMPLE/tailoring/master/attachment/demo.pdf", "self"));
    }

    @Test
    void toResource_RequirementChange_DatenUndLinksOk() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder()
                .project("SAMPLE")
                .tailoring("master")
                .chapter("1.4");

        RequirementChange change = RequirementChange.builder()
                .changeType("SELECTED")
                .user("dummy")
                .old("oldTest")
                .changed("new")
                .build();

        // act
        RequirementChangeResource actual = mapper.toResource(pathContext, change);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getChangeType()).isEqualTo(change.getChangeType());
        assertThat(actual.getOld()).isEqualTo(change.getOld());
        assertThat(actual.getChanged()).isEqualTo(change.getChanged());

        assertThat(actual.getLinks()).isEmpty();
    }

    @Test
    void toResource_MatrixFile_DatenUndLinksOK() {
        // arrange
        PathContextBuilder pathContext = PathContext.builder();

        MatrixFileMeta domain = MatrixFileMeta.builder()
                .name("demo.xlsx")
                .description("demo matrix")
                .catalogueVersion("9.0.0")
                .build();

        // act
        MatrixFileResource actual = mapper.toResource(pathContext, domain);

        // assert
        assertThat(actual).isNotNull();
        assertThat(actual.getLinks()).containsExactlyInAnyOrder(
                Link.of(this.host + "/matrixfile/demo.xlsx", "self"));
    }
}
