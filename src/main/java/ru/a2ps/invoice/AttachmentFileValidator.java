package ru.a2ps.invoice;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
public class AttachmentFileValidator {

    public boolean isValid(MultipartFile file, String extension)
            throws IOException {

        try (InputStream input = file.getInputStream()) {
            byte[] header = input.readNBytes(12);

            return switch (extension.toLowerCase(Locale.ROOT)) {
                case "pdf" -> startsWith(header,
                        new byte[]{'%', 'P', 'D', 'F', '-'});

                case "jpg", "jpeg" -> startsWith(header,
                        new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

                case "png" -> startsWith(header,
                        new byte[]{
                                (byte) 0x89, 'P', 'N', 'G',
                                13, 10, 26, 10
                        });

                case "gif" -> startsWith(header,
                        new byte[]{'G', 'I', 'F', '8'})
                        && (header[4] == '7' || header[4] == '9')
                        && header[5] == 'a';

                case "webp" -> header.length >= 12
                        && startsWith(header, new byte[]{'R', 'I', 'F', 'F'})
                        && header[8] == 'W'
                        && header[9] == 'E'
                        && header[10] == 'B'
                        && header[11] == 'P';

                case "xls" -> startsWith(header,
                        new byte[]{
                                (byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0,
                                (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1
                        });

                case "xlsx" -> isXlsxArchive(file);

                default -> false;
            };
        }
    }

    private boolean startsWith(byte[] data, byte[] signature) {
        if (data.length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {
            if (data[i] != signature[i]) {
                return false;
            }
        }

        return true;
    }

    private boolean isXlsxArchive(MultipartFile file) throws IOException {
        boolean contentTypesFound = false;
        boolean workbookFound = false;

        try (ZipInputStream zip = new ZipInputStream(file.getInputStream())) {
            ZipEntry entry;

            while ((entry = zip.getNextEntry()) != null) {
                if ("[Content_Types].xml".equals(entry.getName())) {
                    contentTypesFound = true;
                }

                if ("xl/workbook.xml".equals(entry.getName())) {
                    workbookFound = true;
                }

                if (contentTypesFound && workbookFound) {
                    return true;
                }
            }
        }

        return false;
    }
}