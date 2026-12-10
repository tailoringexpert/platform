/*-
 * #%L
 * TailoringExpert
 * %%
 * Copyright (C) 2022 - 2026 Michael Bädorf and others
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

import static jakarta.persistence.GenerationType.TABLE;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "Matrix")
@Table(name = "MATRIX")
public class MatrixEntity implements Serializable {

    private static final long serialVersionUID = 61799990L;

    /**
     * Technical ID.
     */
    @Id
    @TableGenerator(name = "SEQ_MATRIX", table = "SEQUENCE", pkColumnName = "SEQ_NAME", valueColumnName = "SEQ_COUNT", pkColumnValue = "SEQ_MATRIX", initialValue = 1)
    @GeneratedValue(strategy = TABLE, generator = "SEQ_MATRIX")
    @Column(name = "MATRIX_ID")
    private Long id;

    /**
     * Name of matrix file.
     */
    @Column(name = "NAME")
    private String name;

    /**
     * Short description/use case of matrix file.
     */
    @Column(name = "DESCRIPTION")
    private String description;

    /**
     * Raw data of the matrix file.
     */
    @Column(name = "DATA")
    private byte[] data;
}
