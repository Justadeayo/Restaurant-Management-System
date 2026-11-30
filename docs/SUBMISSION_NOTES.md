# Notes for the group: finishing `RMS_Project_Plan.docx`

The file is `docs/RMS_Project_Plan.docx`. It is a complete draft: 18 chapters, 2 appendices,
about 13,600 words, 56 pages, 4 figures and 43 tables. Nothing in it is a placeholder except the
cover page details marked with square brackets.

---

## 1. Fill in the cover page

Open the document and replace, on page 1:

| Placeholder | Replace with |
| --- | --- |
| `[Course Code]` | the course code |
| `[Course Title]` | the course title |
| `[Lecturer's Name]` | the lecturer's name and title |
| `__________________` (five rows) | each member's full name |
| `______________` (five rows) | each member's matriculation number |

Also check the institution line ("Federal University of Agriculture, Abeokuta") and the
"College of Physical Sciences / Department of Computer Science" lines. Change them if they are
not correct for your department.

The five rows are already labelled with the five roles used in Chapter 10 and Chapter 13
(coordinator, database, business logic, interface, testing). Keep the same order so the cover,
the work allocation table and the team table agree.

## 2. Check these claims before you present

Two statements in the document describe how the requirements were gathered:

- Chapter 2, opening paragraph: "Our interviews with the owner and two counter staff..."
- Section 5.2: interviews, observation of a lunch service, review of existing records.

If you did those things, leave them. If you did not, change the wording to what actually
happened ("discussions with restaurant staff", "observation of similar small restaurants",
"review of published point-of-sale systems"). A lecturer will often ask "who did you interview
and when?", and the plan must survive that question.

Same rule for Table 5.1: the version numbers are realistic but should match what you really
use. Change any row you are not sure about.

## 3. The table of contents

The contents page already shows the correct page numbers, so you do not have to do anything if
you do not edit the body text. Word will not prompt you to update fields when the file opens.

If you add or remove text, click in the contents, then:

**References → Update Table → Update entire table**

(selecting the whole document and pressing `F9` does the same). Do this last, after all other
edits, so the numbers are final.

## 4. Keeping the formatting while editing

- Type inside the existing paragraphs. Do not paste text from a browser or from another
  document; paste as plain text (`Ctrl+Shift+V`) and then apply the style.
- The body style is already Times New Roman 12 pt, 1.5 line spacing, justified. If a paragraph
  looks different, clear its formatting and re-apply "Normal".
- To start a new page, use `Ctrl+Enter`, not repeated `Enter` presses.
- A new chapter: type the heading and apply **Heading 1**. It starts on a new page by itself.
- New sub-section: **Heading 2**. Sub-sub-section: **Heading 3**.
- In a table, pressing `Tab` in the last cell adds a row with the same appearance.
- Table and figure numbers ("Table 6.1", "Figure 7.2") are typed text, not automatic fields.
  If you insert a table in the middle of a chapter, renumber the later ones in that chapter and
  update the contents.

## 5. Scope: keep this release staff-only

The plan states, in Chapter 4, that the system has **two roles, Manager and Cashier**, and
Section 4.3 explains why there is no customer self-ordering in this release. Chapter 15 records
customer ordering, kitchen display and delivery as future work.

The code in this repository currently goes further than that: it has `CUSTOMER`, `KITCHEN` and
`RIDER` accounts and customer, kitchen and delivery panels. That is fine for the documentation
presentation, because you are presenting the plan, not the code. It becomes a problem at the
demo if you show those screens while this document says they do not exist.

Two honest options:

1. **Present this scope** (recommended). Do not open the customer, kitchen or delivery screens
   during the demonstration. If asked, say they are prototypes for the future work described in
   Chapter 15.
2. **Widen the scope** in the document. That means rewriting Section 4.1, 4.2, 4.5, the use case
   diagram, the role table and parts of Chapters 6, 9 and 11. It is a lot of work and it makes
   the project harder to defend, because a five-role system with delivery and a customer shop
   is a much bigger claim than one semester of work can honestly support.

Either way, do not let the plan and the software contradict each other on the day.

The `web/` module is a scratch channel for members without a PC. Do not mention it, and do not
show it. If it must stay in the repository, move it to a separate branch or an `experiments/`
folder before the demonstration, so that the submission contains one coherent system.

## 6. Before you submit

- [ ] Cover page completed; names spelled correctly; matric numbers correct.
- [ ] Institution, college and department lines verified.
- [ ] The interview/observation wording matches what you actually did.
- [ ] Search the document for `[` (`Ctrl+H`) and confirm no placeholder is left.
- [ ] Contents page numbers refreshed, if you edited anything.
- [ ] Open the file once in Word to confirm it lays out correctly on your machine.
- [ ] Export a PDF for submission if the lecturer asks for one (File → Save As → PDF).
- [ ] Read Chapter 4 and Chapter 15 once more, so that whoever answers questions on scope knows
      exactly what is in and what is out.

## 7. If a diagram needs changing

The four figures (architecture, use cases, entity relationship, process flow) were generated from
source, not drawn by hand, so they can be corrected quickly and re-inserted at the same size.
Ask before editing them in Word: dragging an image distorts the text inside it.

The same applies to the whole document. If a chapter needs a different structure, it is easier to
regenerate the file than to fight the styles by hand.
