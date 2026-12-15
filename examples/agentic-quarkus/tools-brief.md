## Capability
- name: `tools`
- kind: new
- goal: a developer sees what the system is able to do on the agent's behalf and tries a single tool to see what it returns
- responsibility: offer four self-contained tools without business meaning that only compute or look up, and let each be used on its own

## Actors
- primary: a developer
- supporting: none

## Main scenario
1. `list-tools` — the developer asks which tools are on offer.
2. The system returns all four tools (current date and time, calculation, random number, text length), each with its name, one line on what it does, and the inputs it needs; ordered by name; always all tools, no limit; the list is never empty.
3. `use-tool` — the developer names one tool and gives the inputs it needs.
4. The system returns that tool's result:
   - current date and time: the current date and time where the system runs, with the zone stated
   - calculation: the number that results from applying the operation to the two numbers; a division may return a decimal
   - random number: one whole number between the lowest and the highest, both possible
   - text length: the number of characters in the text

## Inputs
- tool name: the name of one tool; required; invalid when no tool on offer has that name
- current date and time inputs: none
- calculation inputs: first number, second number, operation; required: all three; invalid when a number is not a whole or decimal number, the operation is not one of add, subtract, multiply, divide, or the operation is divide and the second number is zero
- random number inputs: lowest, highest; required: both; invalid when either is not a whole number or the lowest is above the highest
- text length inputs: text; required: the text, which may be empty

## Extensions
- 3a. the named tool is not on offer -> reject the request and name the tools that are
- 3b. the calculation is a division by zero -> reject it as invalid input, naming the second number; nothing is computed
- 3c. the text is empty -> the text-length result is 0
- 3d. lowest and highest are the same number -> the random-number result is that number
- 3e. the same request is made again -> it is answered anew; no tool changes anything, so nothing accumulates
- *a. the developer stops after any step -> nothing is kept

## Lifecycle
- none

## Entities
- none

## Out of scope
- tools that change anything — tools only compute or look up
- tools with business meaning — the example's tools are trivial on purpose
- a time zone chosen by the developer — the date and time are always those where the system runs
- written arithmetic expressions — the calculation takes two numbers and one operation
- counting words — the text length is in characters only
- adding or removing tools while the system runs — the four tools are fixed

## Decisions
- record: a developer can list the tools and use a single tool directly _(rejected: listing only; no direct use, which would make `tools` a part of `agent`)_
- record: four tools: current date and time, calculation, random number, text length _(rejected: none; all four offered were chosen)_
- record: a tool behaves exactly the same for the developer and for the agent, with the same set, inputs, result and rejection _(rejected: the agent seeing a different set or different results)_
- record: the calculation takes two numbers and one of four operations, decimals allowed _(rejected: a written expression; whole numbers only)_
- record: the date and time are given in the system's own zone, with the zone stated _(rejected: always UTC; an optional zone as input)_
- record: the random number has two required bounds, both possible results _(rejected: optional bounds defaulting to 1 to 6)_
- record: the text length counts characters _(rejected: words; both)_
- record: the tool list shows name, purpose and inputs, ordered by name _(rejected: name and purpose only)_

## Open issues
- what is each tool's exact name, as the developer and the agent refer to it?
- how many decimal places does a calculation result carry, and how is it rounded?
