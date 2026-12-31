package com.hms.dto.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Generic response DTO containing paginated data")
public class PageResponse<T> {

	@Schema(description = "List of records on the current page")
	private List<T> content;

	@Schema(description = "Current page number (starts from 0)", example = "0")
	private int pageNumber;

	@Schema(description = "Number of records per page", example = "10")
	private int pageSize;

	@Schema(description = "Total number of records across all pages", example = "100")
	private long totalElements;

	@Schema(description = "Total number of available pages", example = "10")
	private int totalPages;

	@Schema(description = "Indicates whether this is the first page", example = "true")
	private boolean first;

	@Schema(description = "Indicates whether this is the last page", example = "false")
	private boolean last;

	@Schema(description = "Indicates whether another page is available", example = "true")
	private boolean hasNext;

	@Schema(description = "Indicates whether a previous page is available", example = "false")
	private boolean hasPrevious;
}
