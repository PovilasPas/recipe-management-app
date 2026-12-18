package com.povilaspas.recipemanagementapp.utils.steps

class Step<T, R>(
    private val transform: (StepValueState<T>) -> StepResult<R>
) {
    fun invoke(value: T): StepResult<R> = execute(StepValueState.Available(value))
    fun execute(input: StepValueState<T>): StepResult<R> = transform(input)

    fun <O> then(next: Step<R, O>): Step<T, O> = Step { input ->
        val first = execute(input)
        val second = next.execute(first.state)

        StepResult(
            state = second.state,
            errors = first.errors + second.errors
        )
    }
}

