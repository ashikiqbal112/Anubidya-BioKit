# Anubidya BioKit

An offline pocket lab toolkit for biology students and researchers, for **Android** and **Windows**.
Type what you need, such as `250 mL 0.5 M NaCl`, and BioKit opens the right tool and does the arithmetic.

![Colony counter on Windows](screenshots/windows-colonies.png)

![Mutation lab in the Learn tab](screenshots/windows-learn.png)

## What it does

| Tool | What you get |
|---|---|
| Solution | Mass to weigh, preparation steps, hazard notes and a bottle label. Built-in list of 115 compounds with molecular weights |
| Dilution | C1V1 = C2V2 with any one value solved, plus serial dilution tables |
| DNA | GC content, primer melting temperature and checks, reverse complement, reading frames, restriction sites |
| Protocols | Gram stain, DNA from strawberry, agarose gel and PCR master mix, with timers and a cited source for each |
| Colonies | Colony count from a plate photo, tap-to-correct, and CFU/mL |
| Learn | Mutation lab, genetics crosses with blood groups, bacterial growth simulator and a quiz |

## Download

Get the files from the **Releases** page of this repository.

- **Android 7.0 or newer:** `AnubidyaBioKit-1.1.0.apk`. Your phone will ask you to allow installing from your browser or file manager. The app asks for no permissions.
- **Windows 10 or 11 (64-bit):** `AnubidyaBioKit-1.1.0-windows.exe`. No installation. It opens in a Microsoft Edge or Chrome window. The file is not code-signed, so SmartScreen may show a warning (More info, then Run anyway).
- **Any other computer:** open `docs/index.html` in a web browser.

## Methods and references

**Primer melting temperature:** nearest-neighbour method with the unified parameters of SantaLucia (1998), with salt correction, at 50 mM Na⁺ and 250 nM total oligo. It matched Biopython `Tm_NN` on 204 test sequences.

**Primer checks:** seven rules of thumb (length 18–24, GC 40–60%, Tm 50–60 °C, G or C at the 3′ end, no more than 3 G/C in the last five bases, no run of four identical bases, no self-pairing 3′ end). Hairpin and dimer energies and genome specificity are not checked; use NCBI Primer-BLAST.

- SantaLucia J Jr (1998). PNAS 95:1460–1465. https://pmc.ncbi.nlm.nih.gov/articles/PMC19045
- Addgene, How to design a primer. https://www.addgene.org/protocols/primer-design
- Thermo Fisher, Primer design guidelines. https://assets.thermofisher.com/TFS-Assets/LSG/manuals/MAN0012618_Guidelines_Primer_Design_UG.pdf
- Smith AC, Hussey MA (2005). Gram Stain Protocols, ASM. https://asm.org/ASM/media/protocol-images/Gram-Stain-Protocols.pdf?ext=.pdf
- NHGRI, How to extract DNA from a strawberry. https://www.genome.gov/sites/default/files/media/files/2023-04/How_to_extract_DNA_from_a_strawberry_508.pdf
- Lee PY et al. (2012). J Vis Exp 62:e3923. https://pmc.ncbi.nlm.nih.gov/articles/PMC4846332
- New England Biolabs, PCR protocol for Taq with Standard Taq Buffer (M0273). https://www.neb.com/en/protocols/taq-dna-polymerase-with-standard-taq-buffer-m0273

## Please read before lab use

- The **colony counter is experimental**. It has been tested on computer-generated plate images only. Check every circle and compare with hand counts.
- Melting temperatures assume 50 mM Na⁺ and 250 nM oligo.
- Molecular weights are calculated from formulas. Check the hydrate or salt form on your bottle.
- A compound without a hazard note is not necessarily safe. Read its safety data sheet.
- Protocols are shortened versions of the cited sources. Follow your own lab's approved protocol, safety rules and data sheets.
- Keep culture plates closed when photographing them.

## Build it yourself

```sh
python3 build.py                                            # makes docs/index.html
KEYSTORE=/full/path/your.jks KEYPASS=yourpassword android/build.sh   # APK
windows/build.sh                                            # EXE
```

Android needs a JDK, `aapt`, `dalvik-exchange`, `zipalign`, `apksigner` and `android.jar`.
Windows needs Go and mingw-w64. All are available as Ubuntu packages or standard downloads.

## Credits

Created by **Md. Ashik Iqbal**, Founder, **Anubidya Lab Bangladesh**.

Fonts: IBM Plex and Bricolage Grotesque, under the SIL Open Font License (see `fonts/`).
