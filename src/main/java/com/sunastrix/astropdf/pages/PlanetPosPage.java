package com.sunastrix.astropdf.pages;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import com.sunastrix.astroganitlib.horo.DesktopHoroNew;
import com.sunastrix.astroganitlib.model.BirthDetailBean;
import com.sunastrix.astropdf.calculation.PlanetAndSunPlanetPositionCalculation;
import com.sunastrix.astropdf.model.BasicPlanetDataModel;
import com.sunastrix.astropdf.model.BasicPlanetSubDataModel;
import com.sunastrix.astropdf.model.PageInfo;
import com.sunastrix.astropdf.util.Constant;

public class PlanetPosPage extends BasePage {

	public PlanetPosPage(DesktopHoroNew desktopHoro, BirthDetailBean birthDetailBean, Constant constant,
			String langCode) {
		this.desktopHoro = desktopHoro;
		this.birthDetailBean = birthDetailBean;
		this.constant = constant;
		this.langCode = langCode;
		if (!langCode.equals("0")) {
			headingFontSize = 18f;
			subHeadingFontSize = 12f;
			tableHeadingFontSize = 14f;
			tableContentFontSize = 11f;

		}
	}

	public PageInfo drawPage(PDDocument document, PDType0Font poppinsRegularFont, PDType0Font krutiDevRegularFont) {
		String pageHeading = constant.getPlanetAndSubPlanetPositions();

		this.document = document;
		this.poppinsRegularFont = poppinsRegularFont;
		this.krutiDevRegularFont = krutiDevRegularFont;
		PageDetail pageDetail = addPage(pageHeading);

		try (PDPageContentStream cs = new PDPageContentStream(document, pageDetail.getPage())) {

			this.contentStream = cs;
			drawShape.initialize(pageHeight, pageWidth, document, cs);
			drawColorShape.initialize(pageHeight, pageWidth, document, cs);
			drawPageBorder(document, pageDetail.getPage());
			drawCornerImages();
			drawHeader1(pageWidth, pageHeight, krutiDevRegularFont, pageHeading, headingFontSize);

			// Draw Basic Details
			float tableX = 35f;
			float tableY = 680f;
			float tableWidth = pageWidth - 70;
			float tableHeight = 26 + 13 * 19 + 7 * 1;

			float bgX = tableX - 10f;
			float bgY = tableY - tableHeight + 26 - 15f;
			float bgWidth = tableWidth + 19f;
			float bgHeight = tableHeight + 37f;

			float headWidth = 170f;
			float headHeight = 26f;
			float headMargin = 13.2f;
			drawBgWithHeader(bgX, bgY, bgWidth, bgHeight, headWidth, headHeight, headMargin,
					constant.getPlanetPosition(), (int) subHeadingFontSize);
			drawPlanetTable(tableX, tableY, tableWidth);
			tableY -= (tableHeight + 65);
			bgX = tableX - 10f;
			bgY = tableY - tableHeight + 26 - 15f;
			bgWidth = tableWidth + 19f;
			bgHeight = tableHeight + 37f;
			drawBgWithHeader(bgX, bgY, bgWidth, bgHeight, headWidth, headHeight, headMargin,
					constant.getSubPlanetPosition(), (int) subHeadingFontSize);
			drawSubPlanetTable(tableX, tableY, tableWidth);
			drawFooter(poppinsRegularFont, poppinsRegularFont, 15);

		} catch (Exception e) {
			System.out.print(e.getMessage());
			e.printStackTrace();
		}
		return pageDetail.getPageInfo();
	}

	private void drawPlanetTable(float x, float y, float width) throws IOException {
		float tx = x;
		float ty = y;
		float headerHeight = 26f;
		float rowHeight = 19f;
		float radius = 8;
		int rowCount = 13;
		float divider = 1f;
		Color gradientEnd = new Color(255, 174, 35);
		Color gradientStart = new Color(235, 78, 0);
		Color outerBorderColor = new Color(215, 125, 40);
		Color gridColor = new Color(225, 215, 200);
		Color rowColor;

		drawColorShape.drawTopRoundedGradientRect(tx, ty, width, headerHeight, radius - 2, gradientStart, gradientEnd,
				false);
		ty -= .5;
		drawColorShape.drawLine(tx, ty, tx + width, ty, 1f, gridColor);

		for (int i = 0; i < rowCount; i++) {
			ty = ty - rowHeight - .5f;
			if (i % 2 == 0) {
				rowColor = Color.white; // new Color(252, 246, 235);
			} else {
				rowColor = new Color(251, 241, 225);
			}
			contentStream.setNonStrokingColor(rowColor);
			if (i == rowCount - 1) {
				drawColorShape.drawSolidBottomRoundedRectangle(tx, ty, width, rowHeight, radius, rowColor);
			} else {
				drawColorShape.drawSolidRectAngle(tx, ty, width, rowHeight, rowColor);
				ty -= .5;
				drawColorShape.drawLine(tx, ty, tx + width, ty, 1, gridColor);
			}
		}

		float[] columnWidth = { 90f, 90f, 150f, 115f };
		float cx = x;
		float tableHeight = headerHeight + rowCount * rowHeight + rowCount * divider;
		for (int i = 0; i < columnWidth.length; i++) {
			cx += columnWidth[i];
			drawColorShape.drawLine(cx, ty, cx, ty + tableHeight, 1f, gridColor);
		}
		contentStream.saveGraphicsState();
		contentStream.setStrokingColor(outerBorderColor);
		contentStream.setLineWidth(1f);
		drawColorShape.drawRoundedRectangle(tx, ty, width, tableHeight, radius);
		contentStream.stroke();
		contentStream.restoreGraphicsState();
		populatePlanetDetail(x, y, width);
	}

	void populatePlanetDetail(float x, float y, float width) throws IOException {
		ArrayList<BasicPlanetDataModel> list = new PlanetAndSunPlanetPositionCalculation(desktopHoro)
				.getPlanetsData(constant);
		String[] heading = constant.getPlanetPosHeading();
		float headerHeight = 26f;
		float tx = x;
		float starty = utility.getTextBaseline(krutiDevRegularFont, y, headerHeight, tableHeadingFontSize);
		float rowHeight = 19f;
		float boxWidth = 50;
		float horizontalGap = (width - boxWidth) / 13;
		float[] columnWidth = { 90f, 90f, 150f, 115f, 74.0f };
		for (int i = 0; i < heading.length; i++) {
			drawColorShape.drawCenteredBoldText(tx, columnWidth[i], starty, heading[i], (int) tableHeadingFontSize,
					krutiDevRegularFont, Color.WHITE);
			tx += columnWidth[i];
		}
		starty = starty - headerHeight - 3f;
		starty = utility.getTextBaseline(krutiDevRegularFont, starty, rowHeight, tableContentFontSize);
		BasicPlanetDataModel basicPlanetDataModel;
		for (int i = 0; i < list.size(); i++) {
			basicPlanetDataModel = list.get(i);
			tx = x;

			drawColorShape.drawCenteredBoldText(tx, columnWidth[0], starty, basicPlanetDataModel.getPlaName(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);

			tx += columnWidth[0];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[1], starty,
					String.valueOf(basicPlanetDataModel.getSign()), (int) tableContentFontSize, krutiDevRegularFont,
					planetColors[i]);

			tx += columnWidth[1];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[2], starty, basicPlanetDataModel.getDegree(),
					(int) tableContentFontSize, poppinsRegularFont, planetColors[i]);

			tx += columnWidth[2];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[3], starty,
					String.valueOf(basicPlanetDataModel.getNaks()), (int) tableContentFontSize, krutiDevRegularFont,
					planetColors[i]);

			tx += columnWidth[3];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[4], starty,
					String.valueOf(basicPlanetDataModel.getPlaCharan()), (int) tableContentFontSize, poppinsRegularFont,
					planetColors[i]);

			starty -= rowHeight + 1;
		}

	}

	private void drawSubPlanetTable(float x, float y, float width) throws IOException {
		float tx = x;
		float ty = y;
		float headerHeight = 26f;
		float rowHeight = 19f;
		float radius = 8;
		int rowCount = 13;
		float divider = 1f;
		Color gradientEnd = new Color(255, 174, 35);
		Color gradientStart = new Color(235, 78, 0);
		Color outerBorderColor = new Color(215, 125, 40);
		Color gridColor = new Color(225, 215, 200);
		Color rowColor;

		drawColorShape.drawTopRoundedGradientRect(tx, ty, width, headerHeight, radius - 2, gradientStart, gradientEnd,
				false);
		ty -= .5;
		drawColorShape.drawLine(tx, ty, tx + width, ty, 1f, gridColor);

		for (int i = 0; i < rowCount; i++) {
			ty = ty - rowHeight - .5f;
			if (i % 2 == 0) {
				rowColor = Color.WHITE;// new Color(252, 246, 235);
			} else {
				rowColor = new Color(251, 241, 225);
			}
			contentStream.setNonStrokingColor(rowColor);
			if (i == rowCount - 1) {
				drawColorShape.drawSolidBottomRoundedRectangle(tx, ty, width, rowHeight, radius, rowColor);
			} else {
				drawColorShape.drawSolidRectAngle(tx, ty, width, rowHeight, rowColor);
				ty -= .5;
				drawColorShape.drawLine(tx, ty, tx + width, ty, 1, gridColor);

			}

		}

		System.out.println("Width--" + width);
		// float[] columnWidth = { 90f, 90f, 150f, 110f };
		float[] columnWidth = { 90f, 160f, 66f, 66f, 66f };
		float cx = x;
		float tableHeight = headerHeight + rowCount * rowHeight + rowCount * divider;
		for (int i = 0; i < columnWidth.length; i++) {
			cx += columnWidth[i];
			System.out.println(cx);
			drawColorShape.drawLine(cx, ty, cx, ty + tableHeight, 1f, gridColor);
		}
		contentStream.saveGraphicsState();
		contentStream.setStrokingColor(outerBorderColor);
		contentStream.setLineWidth(1f);
		drawColorShape.drawRoundedRectangle(tx, ty, width, tableHeight, radius);
		contentStream.stroke();
		contentStream.restoreGraphicsState();
		populateSubPlanetDetail(x, y, width);
	}

	void populateSubPlanetDetail(float x, float y, float width) throws IOException {
		ArrayList<BasicPlanetSubDataModel> list = new PlanetAndSunPlanetPositionCalculation(desktopHoro)
				.getPlanetsSubData(constant);
		String[] heading = constant.getSubPlanetPosHeading();
		float headerHeight = 26f;
		float tx = x;
		float starty = utility.getTextBaseline(krutiDevRegularFont, y, headerHeight, tableHeadingFontSize);
		float rowHeight = 19f;
		float boxWidth = 50;
		float horizontalGap = (width - boxWidth) / 13;
		float[] columnWidth = { 90f, 160f, 66f, 66f, 66f, 66f };
		for (int i = 0; i < heading.length; i++) {
			drawColorShape.drawCenteredBoldText(tx, columnWidth[i], starty, heading[i], (int) tableHeadingFontSize,
					krutiDevRegularFont, Color.WHITE);
			tx += columnWidth[i];
		}
		starty = starty - headerHeight - 3f;
		starty = utility.getTextBaseline(krutiDevRegularFont, starty, rowHeight, tableContentFontSize);
		BasicPlanetSubDataModel basicPlanetSubDataModel;
		for (int i = 0; i < list.size(); i++) {
			basicPlanetSubDataModel = list.get(i);
			tx = x;
			drawColorShape.drawCenteredBoldText(tx, columnWidth[0], starty, basicPlanetSubDataModel.getPlaName(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);

			tx += columnWidth[0];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[1], starty,
					String.valueOf(basicPlanetSubDataModel.getPlaDeg()), 10, poppinsRegularFont, planetColors[i]);

			tx += columnWidth[1];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[2], starty, basicPlanetSubDataModel.getSignLord(),
					(int) tableContentFontSize, krutiDevRegularFont, planetColors[i]);

			tx += columnWidth[2];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[3], starty,
					String.valueOf(basicPlanetSubDataModel.getNakshLord()), (int) tableContentFontSize,
					krutiDevRegularFont, planetColors[i]);

			tx += columnWidth[3];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[4], starty,
					String.valueOf(basicPlanetSubDataModel.getSubLord()), (int) tableContentFontSize,
					krutiDevRegularFont, planetColors[i]);

			tx += columnWidth[4];
			drawColorShape.drawCenteredBoldText(tx, columnWidth[5], starty,
					String.valueOf(basicPlanetSubDataModel.getSubLord()), (int) tableContentFontSize,
					krutiDevRegularFont, planetColors[i]);

			starty -= rowHeight + 1;
		}

	}

}
