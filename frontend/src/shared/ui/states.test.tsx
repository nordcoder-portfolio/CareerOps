import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { EmptyState } from "./empty-state";
import { ErrorState } from "./error-state";
import { LoadingState } from "./loading-state";

describe("shared states", () => {
  it("renders loading, empty, and error states", () => {
    const handleRetry = vi.fn();

    render(
      <div>
        <LoadingState description="Fetching companies" title="Loading companies" />
        <EmptyState
          description="No companies have been added yet."
          title="No companies"
        />
        <ErrorState
          description="The server returned a validation error."
          onRetry={handleRetry}
        />
      </div>,
    );

    expect(screen.getByText("Loading companies")).toBeInTheDocument();
    expect(screen.getByText("No companies")).toBeInTheDocument();
    expect(screen.getByText("Something went wrong")).toBeInTheDocument();
    screen.getByRole("button", { name: "Try again" }).click();
    expect(handleRetry).toHaveBeenCalledTimes(1);
  });
});
